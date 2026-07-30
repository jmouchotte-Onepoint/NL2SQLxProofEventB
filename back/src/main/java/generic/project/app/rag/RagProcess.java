package generic.project.app.rag;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import generic.project.app.rag.dto.TableDto;
import generic.project.app.type.mapper.ColumnMapper;
import generic.project.app.type.dico.ColumnDef;
import generic.project.app.ngram.NgramPreprocess;
import generic.project.app.ngram.NgramMatcher;
import generic.project.app.ngram.context.NgramMatch;
import generic.project.app.ngram.config.NgramIndex;
import generic.project.app.type.dico.JoinDef;
import generic.project.app.type.dico.TableDef;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@AllArgsConstructor
@Transactional(readOnly = true)
public class RagProcess {

    private final Map<String, TableDef> buildDico;

    private final NgramPreprocess ngramPreprocess;
    private final NgramMatcher ngramMatcher;

    private final NgramIndex tableNgramIndex;
    private final Map<String, NgramIndex> columnsNgramIndex;

    public RagContext getBestTableColumnJoinsFromQuestion(String question){
        RagContext ragContext = new RagContext();
        List<String> tokenQuestion = ngramPreprocess.tokenizeInput(question);
        getBestTables(ragContext, tokenQuestion);
        getBestColumsAndJoins(ragContext, tokenQuestion);
        return ragContext;
    }

    private void getBestTables(RagContext ragContext, List<String> tokenQuestion) {
        List<String> normalizedTableToken =  ngramPreprocess.buildTokenNgramList(tokenQuestion, 1, 4);
        List<NgramMatch> matches = ngramMatcher.getNgramResults(normalizedTableToken, tableNgramIndex, 0.12);
        if (matches == null || matches.isEmpty()) return;

        int limit = Math.min(matches.size(), 6);
        for (int i = 0; i < limit; i++) {
            NgramMatch match = matches.get(i);
            String schemaTableName = match.label();
            var dicoEntry = buildDico.get(schemaTableName);
            if (dicoEntry == null) continue;
            // Ajout de la nouvelle entrée
            TableDto tableDto = new TableDto();
            tableDto.setDescription(dicoEntry.description());
            ragContext.getDicoPrompt().put(schemaTableName, tableDto);
            ragContext.addTable(schemaTableName);
        }
    }

    private void getBestColumsAndJoins(RagContext ragContext, List<String> tokenQuestion){
        // Construction pour les tables
        List<String> normalizedColumnsTokens =  ngramPreprocess.buildTokenNgramList(tokenQuestion, 1, 2);

        for (String tableName : ragContext.getBestTables()) {
            int cpt = 0;

            // Récupération des informations de la table
            TableDef tableData = buildDico.get(tableName);

            // Récupération selon cosinus
            NgramIndex index = columnsNgramIndex.get(tableName);
            List<NgramMatch> ngramResultsList = ngramMatcher.getNgramResults(normalizedColumnsTokens, index, 0.20);

            // Récupération des informations dans le DTO
            TableDto tableDto = ragContext.getDicoPrompt().get(tableName);
            if (tableDto == null || tableData == null) continue;

            for (NgramMatch ngramResult : ngramResultsList) {
                String columnName = ngramResult.label();
                double score = ngramResult.score();

                // Récupération des informations du dictionnaire
                ColumnDef columnDef = tableData.columns().get(columnName);
                if (Objects.isNull(columnDef)) continue;

                // Selection des meilleurs Joins
                if (isBestJoinAdding(ragContext, tableData, tableDto, columnName, score)){
                    ragContext.addColumn(columnDef.name());
                    tableDto.addColumn(columnName, ColumnMapper.toColmunDto(columnDef));
                }
                // Selection des meilleurs Colonnes si pas déjà Joins
                else if(isBestColumns(tableData, columnDef, score, cpt)){
                    ragContext.addColumn(columnDef.name());
                    tableDto.addColumn(columnName, ColumnMapper.toColmunDto(columnDef));
                    cpt ++;
                }
            }
        }
    }

    private boolean isBestColumns(TableDef tableData, ColumnDef columnDef, double score, int cpt) {
        // Selection des meilleurs colonnes
        if (Boolean.TRUE.equals(columnDef.gold())){
            return true;
        } else if (Boolean.TRUE.equals(tableData.gold())) {
            return cpt < 5 && score > 0.25;
        } else return cpt < 6;
    }

    private boolean isBestJoinAdding(RagContext ragContext, TableDef tableData, TableDto tableDto, String columnName, double score) {
        JoinDef joinDef = tableData.joins().get(columnName);
        if (!Objects.isNull(joinDef) && score > 0.25 && ragContext.getBestTables().contains(joinDef.source())) {
            // Ajout des Joins
            ragContext.addJoin(joinDef.name(),joinDef.sourceName());
            tableDto.addJoin(columnName, joinDef.sourceName());
            return true;
        }
        return false;
    }
}

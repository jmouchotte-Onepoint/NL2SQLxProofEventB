package generic.project.app.ngram.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class NgramVector {
    private double norm;
    private Map<String, Double> tf = new HashMap<>();
    private Map<String, Double> tfIdf = new HashMap<>();
}
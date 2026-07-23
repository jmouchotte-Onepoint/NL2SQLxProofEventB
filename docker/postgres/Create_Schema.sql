-- SQL-only bootstrap to avoid shell script permission issues in container init.

do
$$
begin
	if not exists (select 1 from pg_roles where rolname = 'keycloak') then
		create role keycloak login password 'keycloak';
	end if;
end
$$;

create schema if not exists keycloak authorization keycloak;
grant all privileges on schema keycloak to keycloak;
grant usage on schema keycloak to keycloak;
alter default privileges in schema keycloak grant all on tables to keycloak;
alter default privileges in schema keycloak grant all on sequences to keycloak;

create schema if not exists main_facts;
create schema if not exists core_dimensions;
create schema if not exists ref_data;

create table if not exists core_dimensions.dim_salarie (
	salarie_id bigint primary key,
	matricule varchar(32),
	prenom varchar(128),
	nom varchar(128)
);

create table if not exists core_dimensions.dim_etablissement (
	etablissement_id bigint primary key,
	siret varchar(14),
	nom_etablissement varchar(255)
);

create table if not exists ref_data.ref_code_type_contrat (
	code varchar(32) primary key,
	code_family varchar(64),
	libelle varchar(255)
);

create table if not exists main_facts.fact_contrat (
	contrat_id bigint primary key,
	salarie_id bigint,
	etablissement_rattachement_id bigint,
	code_type_contrat varchar(32),
	taux_travail_mensuel numeric(5,2),
	date_fin_previsionnelle date,
	_deleted timestamp null
);

insert into core_dimensions.dim_salarie (salarie_id, matricule, prenom, nom)
values
	(101, 'EMP-101', 'Alex', 'Martin'),
	(102, 'EMP-102', 'Camille', 'Durand'),
	(103, 'EMP-103', 'Sam', 'Bernard')
on conflict (salarie_id) do nothing;

insert into core_dimensions.dim_etablissement (etablissement_id, siret, nom_etablissement)
values
	(201, '11111111111111', 'Etablissement A'),
	(202, '22222222222222', 'Etablissement B')
on conflict (etablissement_id) do nothing;

insert into ref_data.ref_code_type_contrat (code, code_family, libelle)
values
	('APP', 'CONTRAT_TYPE', 'Contrat apprentissage'),
	('CDD', 'CONTRAT_TYPE', 'Contrat a duree determinee'),
	('CDI', 'CONTRAT_TYPE', 'Contrat a duree indeterminee')
on conflict (code) do nothing;

insert into main_facts.fact_contrat (
	contrat_id,
	salarie_id,
	etablissement_rattachement_id,
	code_type_contrat,
	taux_travail_mensuel,
	date_fin_previsionnelle,
	_deleted
)
values
	(1, 101, 201, 'APP', 100.00, date '2026-12-31', null),
	(2, 102, 201, 'CDD', 80.00, date '2026-08-31', null),
	(3, 103, 202, 'APP', 50.00, date '2026-09-30', now())
on conflict (contrat_id) do nothing;

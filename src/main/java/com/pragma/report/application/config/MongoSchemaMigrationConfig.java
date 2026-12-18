package com.pragma.report.application.config;

import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.schema.JsonSchemaProperty;
import org.springframework.data.mongodb.core.schema.MongoJsonSchema;
import org.springframework.data.mongodb.core.validation.Validator;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Ejecutor automático de migraciones reactivas para MongoDB en modo desarrollo.
 *
 * Historial versionado por historia de usuario:
 * - V1 (HU 8): Crea la colección de reportes de bootcamps con validación de esquema e índice único por bootcampId.
 * - V2 (HU 9): Crea el índice descendente sobre la cantidad de personas inscritas para consultar el bootcamp más exitoso.
 */
@Configuration
@ConditionalOnProperty(name = "app.mongo.migrations.enabled", havingValue = "true")
@Slf4j
public class MongoSchemaMigrationConfig {

    private static final String MIGRATIONS_COLLECTION = "schema_migrations";
    private static final String BOOTCAMP_REPORTS_COLLECTION = "bootcamp_reports";
    private static final String V1_ID = "V1__hu8_create_bootcamp_reports_collection";
    private static final String V2_ID = "V2__hu9_add_most_popular_bootcamp_index";

    @Bean
    public ApplicationRunner mongoMigrationRunner(ReactiveMongoTemplate mongoTemplate) {
        return args -> applyV1Hu8Migration(mongoTemplate)
                .then(applyV2Hu9Migration(mongoTemplate))
                .doOnSuccess(ignored -> log.info("Migraciones de MongoDB verificadas correctamente"))
                .doOnError(ex -> log.error("Error al aplicar las migraciones de MongoDB", ex))
                .subscribe();
    }

    private Mono<Void> applyV1Hu8Migration(ReactiveMongoTemplate mongoTemplate) {
        Query query = Query.query(Criteria.where("_id").is(V1_ID));
        return mongoTemplate.exists(query, MIGRATIONS_COLLECTION)
                .flatMap(alreadyApplied -> {
                    if (Boolean.TRUE.equals(alreadyApplied)) {
                        return Mono.empty();
                    }
                    log.info("Aplicando migración MongoDB {}...", V1_ID);
                    return ensureBootcampReportsCollection(mongoTemplate)
                            .then(createUniqueBootcampIndex(mongoTemplate))
                            .then(recordMigration(mongoTemplate, V1_ID,
                                    "HU 8: Creación de colección de reportes de bootcamps con índice único por bootcampId"));
                });
    }

    private Mono<Void> applyV2Hu9Migration(ReactiveMongoTemplate mongoTemplate) {
        Query query = Query.query(Criteria.where("_id").is(V2_ID));
        return mongoTemplate.exists(query, MIGRATIONS_COLLECTION)
                .flatMap(alreadyApplied -> {
                    if (Boolean.TRUE.equals(alreadyApplied)) {
                        return Mono.empty();
                    }
                    log.info("Aplicando migración MongoDB {}...", V2_ID);
                    Index mostPopularIdx = new Index()
                            .on("enrolledPersonsCount", Sort.Direction.DESC)
                            .named("idx_bootcamp_reports_enrolled_desc");
                    return mongoTemplate.indexOps(BOOTCAMP_REPORTS_COLLECTION)
                            .ensureIndex(mostPopularIdx)
                            .then(recordMigration(mongoTemplate, V2_ID,
                                    "HU 9: Índice descendente por cantidad de inscritos para consultar el bootcamp más popular"));
                });
    }

    private Mono<Void> ensureBootcampReportsCollection(ReactiveMongoTemplate mongoTemplate) {
        MongoJsonSchema schema = MongoJsonSchema.builder()
                .required("bootcampId", "name", "description", "launchDate", "duration",
                        "capabilitiesCount", "technologiesCount", "enrolledPersonsCount")
                .properties(
                        JsonSchemaProperty.int64("bootcampId"),
                        JsonSchemaProperty.string("name"),
                        JsonSchemaProperty.string("description"),
                        JsonSchemaProperty.string("launchDate"),
                        JsonSchemaProperty.int32("duration"),
                        JsonSchemaProperty.int32("capabilitiesCount"),
                        JsonSchemaProperty.int32("technologiesCount"),
                        JsonSchemaProperty.int32("enrolledPersonsCount")
                )
                .build();

        CollectionOptions options = CollectionOptions.empty()
                .validator(Validator.schema(schema));

        return mongoTemplate.collectionExists(BOOTCAMP_REPORTS_COLLECTION)
                .flatMap(exists -> Boolean.TRUE.equals(exists)
                        ? Mono.empty()
                        : mongoTemplate.createCollection(BOOTCAMP_REPORTS_COLLECTION, options).then());
    }

    private Mono<Void> createUniqueBootcampIndex(ReactiveMongoTemplate mongoTemplate) {
        Index uniqueBootcampId = new Index()
                .on("bootcampId", Sort.Direction.ASC)
                .unique()
                .named("uk_bootcamp_reports_bootcamp_id");
        return mongoTemplate.indexOps(BOOTCAMP_REPORTS_COLLECTION)
                .ensureIndex(uniqueBootcampId)
                .then();
    }

    private Mono<Void> recordMigration(ReactiveMongoTemplate mongoTemplate, String id, String description) {
        Document migrationDoc = new Document("_id", id)
                .append("description", description)
                .append("appliedAt", Instant.now().toString());
        return mongoTemplate.insert(migrationDoc, MIGRATIONS_COLLECTION).then();
    }
}

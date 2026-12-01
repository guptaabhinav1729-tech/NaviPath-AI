package com.navipath.ai.config;

import com.navipath.ai.assessment.entity.*;
import com.navipath.ai.auth.entity.RefreshToken;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.career.entity.*;
import com.navipath.ai.goal.entity.UserGoal;
import com.navipath.ai.learning.entity.*;
import com.navipath.ai.profile.entity.*;
import com.navipath.ai.progress.entity.CareerPassportEntry;
import com.navipath.ai.roadmap.entity.*;
import com.navipath.ai.transition.entity.CareerTransitionMapping;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Offline structural, type, and required-column contract check verifying every JPA entity's
 * @Table and @Column mappings match the canonical Flyway DDL migrations (V1-V7) in db/migration/.
 * Complements live MySQL ddl-auto: validate execution against navipath_ai_test.
 */
class EntitySchemaContractTest {

    private static final List<Class<?>> ENTITIES = List.of(
            User.class,
            RefreshToken.class,
            Skill.class,
            UserProfile.class,
            UserEducation.class,
            UserExperience.class,
            UserSkill.class,
            AssessmentQuestion.class,
            AssessmentAttempt.class,
            AssessmentResponse.class,
            AssessmentDimensionScore.class,
            AssessmentResult.class,
            CareerSector.class,
            CareerDomain.class,
            CareerRole.class,
            RoleSkillRequirement.class,
            CareerTransitionMapping.class,
            UserGoal.class,
            LearningProvider.class,
            LearningResource.class,
            LearningResourceSkill.class,
            LearningResourceRole.class,
            UserResourceBookmark.class,
            UserRoadmap.class,
            RoadmapPhase.class,
            RoadmapMilestone.class,
            MilestoneCompletionRecord.class,
            CareerPassportEntry.class
    );

    @Test
    void allEntityTablesColumnsTypesAndRequiredFieldsMatchCanonicalFlywayMigrations() throws Exception {
        ParsedDdl parsed = parseMigrationColumns(
                Path.of("src/main/resources/db/migration/V1__m00_m01_foundation_auth.sql"),
                Path.of("src/main/resources/db/migration/V2__m02_user_profiles_and_skills.sql"),
                Path.of("src/main/resources/db/migration/V3__m03_riasec_assessment.sql"),
                Path.of("src/main/resources/db/migration/V4__m04_career_knowledge_base_schema.sql"),
                Path.of("src/main/resources/db/migration/V6__m05_m06_m07_intelligence_and_goals.sql"),
                Path.of("src/main/resources/db/migration/V7__m08_m09_m10_learning_roadmaps_passport.sql")
        );

        for (Class<?> entity : ENTITIES) {
            Table tableAnn = entity.getAnnotation(Table.class);
            assertThat(tableAnn).as("Entity %s missing @Table", entity.getSimpleName()).isNotNull();
            String tableName = tableAnn.name();
            assertThat(parsed.tableColumns()).as("Table %s missing in V1-V7 DDL", tableName).containsKey(tableName);

            Map<String, String> ddlColumns = parsed.tableColumns().get(tableName);
            Set<String> mappedCols = new HashSet<>();
            for (Field field : entity.getDeclaredFields()) {
                Column colAnn = field.getAnnotation(Column.class);
                if (colAnn != null) {
                    mappedCols.add(colAnn.name());
                    assertThat(ddlColumns)
                            .as("Column %s.%s (mapped by %s.%s) missing in canonical DDL",
                                    tableName, colAnn.name(), entity.getSimpleName(), field.getName())
                            .containsKey(colAnn.name());

                    assertJavaFieldMatchesMySqlType(entity, field, colAnn.name(), ddlColumns.get(colAnn.name()));
                }
            }
            for (String requiredCol : parsed.requiredNonDefaultColumns().getOrDefault(tableName, Set.of())) {
                assertThat(mappedCols)
                        .as("Required NOT NULL column %s.%s without DDL DEFAULT must be mapped on %s",
                                tableName, requiredCol, entity.getSimpleName())
                        .contains(requiredCol);
            }
        }
    }

    private void assertJavaFieldMatchesMySqlType(Class<?> entity, Field field, String colName, String sqlType) {
        Class<?> javaType = field.getType();
        String location = entity.getSimpleName() + "." + field.getName() + " -> " + colName + " (" + sqlType + ")";

        if (sqlType.startsWith("TINYINT(1)")) {
            assertThat(javaType).as(location).isIn(Boolean.class, boolean.class);
        } else if (sqlType.startsWith("TINYINT")) {
            assertThat(javaType).as(location).isIn(Byte.class, byte.class);
        } else if (sqlType.startsWith("SMALLINT")) {
            assertThat(javaType).as(location).isIn(Short.class, short.class);
        } else if (sqlType.startsWith("BIGINT")) {
            assertThat(javaType).as(location).isIn(Long.class, long.class);
        } else if (sqlType.startsWith("INT")) {
            assertThat(javaType).as(location).isIn(Integer.class, int.class);
        } else if (sqlType.startsWith("DECIMAL")) {
            assertThat(javaType).as(location).isEqualTo(BigDecimal.class);
        } else if (sqlType.startsWith("DATETIME") || sqlType.startsWith("TIMESTAMP")) {
            assertThat(javaType).as(location).isEqualTo(Instant.class);
        } else if (sqlType.startsWith("DATE")) {
            assertThat(javaType).as(location).isEqualTo(LocalDate.class);
        } else if (sqlType.startsWith("VARCHAR") || sqlType.startsWith("CHAR") || sqlType.contains("TEXT")) {
            Enumerated enumerated = field.getAnnotation(Enumerated.class);
            if (javaType.isEnum()) {
                assertThat(enumerated).as(location + " missing @Enumerated(STRING)").isNotNull();
                assertThat(enumerated.value()).as(location).isEqualTo(EnumType.STRING);
            } else {
                assertThat(javaType).as(location).isEqualTo(String.class);
            }
        }
    }

    private ParsedDdl parseMigrationColumns(Path... paths) throws Exception {
        Map<String, Map<String, String>> result = new HashMap<>();
        Map<String, Set<String>> requiredCols = new HashMap<>();
        Pattern tablePattern = Pattern.compile(
                "CREATE\\s+TABLE(?:\\s+IF\\s+NOT\\s+EXISTS)?\\s+`?([a-z_]+)`?\\s*\\((.*?)\\)\\s*ENGINE=InnoDB",
                Pattern.DOTALL | Pattern.CASE_INSENSITIVE
        );

        for (Path p : paths) {
            String sql = Files.readString(p);
            Matcher matcher = tablePattern.matcher(sql);
            while (matcher.find()) {
                String tableName = matcher.group(1);
                String body = matcher.group(2);
                Map<String, String> cols = new LinkedHashMap<>();
                Set<String> req = new LinkedHashSet<>();
                for (String line : body.split("\\r?\\n")) {
                    String trimmed = line.replaceFirst("--.*$", "").trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("CONSTRAINT")
                            || trimmed.startsWith("INDEX") || trimmed.startsWith("KEY")
                            || trimmed.startsWith("PRIMARY") || trimmed.startsWith("UNIQUE")
                            || trimmed.startsWith("CHECK")) {
                        continue;
                    }
                    String[] tokens = trimmed.split("\\s+");
                    if (tokens.length >= 2) {
                        String colName = tokens[0].replace("`", "");
                        if (colName.matches("[a-z_]+")) {
                            String colType = tokens[1].replace(",", "").toUpperCase(Locale.ROOT);
                            cols.put(colName, colType);
                            String upperLine = trimmed.toUpperCase(Locale.ROOT);
                            if (upperLine.contains("NOT NULL")
                                    && !upperLine.contains("AUTO_INCREMENT")
                                    && !upperLine.contains("DEFAULT")
                                    && !upperLine.contains("GENERATED ALWAYS")) {
                                req.add(colName);
                            }
                        }
                    }
                }
                result.put(tableName, cols);
                requiredCols.put(tableName, req);
            }
        }
        return new ParsedDdl(result, requiredCols);
    }

    private record ParsedDdl(
            Map<String, Map<String, String>> tableColumns,
            Map<String, Set<String>> requiredNonDefaultColumns) {
    }
}

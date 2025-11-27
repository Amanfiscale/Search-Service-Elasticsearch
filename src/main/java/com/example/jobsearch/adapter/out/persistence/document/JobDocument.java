package com.example.jobsearch.adapter.out.persistence.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.Setting;
import org.springframework.data.elasticsearch.annotations.Mapping;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "jobs")
@Setting(settingPath = "elasticsearch/job-index-settings.json")
@Mapping(mappingPath = "elasticsearch/job-index-mapping.json")
public class JobDocument {

    @Id
    private String id;

    @Field(type = FieldType.Text)
    private String title;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Text)
    private String companyName;

    @Field(type = FieldType.Keyword)
    private List<String> skills;

    @Field(type = FieldType.Object)
    private LocationDocument location;

    @Field(type = FieldType.Object)
    private SalaryDocument salary;

    @Field(type = FieldType.Keyword)
    private String employmentType;

    @Field(type = FieldType.Keyword)
    private String experienceLevel;

    @Field(type = FieldType.Keyword)
    private String category;

    @Field(type = FieldType.Date, format = {}, pattern = "uuuu-MM-dd'T'HH:mm:ss || uuuu-MM-dd || epoch_millis")
    private LocalDateTime publishedAt;

    @Field(type = FieldType.Boolean)
    private boolean active;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDocument {
        @Field(type = FieldType.Keyword)
        private String city;

        @Field(type = FieldType.Keyword)
        private String country;

        @Field(type = FieldType.Boolean)
        private boolean remote;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalaryDocument {
        @Field(type = FieldType.Integer)
        private Integer min;

        @Field(type = FieldType.Integer)
        private Integer max;

        @Field(type = FieldType.Keyword)
        private String currency;
    }
}

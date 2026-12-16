package com.eduflow.infra.dailyrecord.rest;

import com.eduflow.infra.dailyrecord.application.DailyRecordApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DailyClassRecordRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DailyClassRecordView;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/daily-class-records")
public class DailyRecordsResource {
    private final DailyRecordApplicationService records;

    public DailyRecordsResource(DailyRecordApplicationService records) {
        this.records = records;
    }

    @GetMapping
    public List<DailyClassRecordView> search() {
        return records.searchClassRecords();
    }

    @PostMapping
    public ResponseEntity<DailyClassRecordView> create(@Valid @RequestBody DailyClassRecordRequest request) {
        DailyClassRecordView record = records.createClassRecord(request);
        return RestResponses.created("/api/v1/daily-class-records/" + record.id(), record);
    }
}

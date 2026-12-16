package com.eduflow.infra.dailyrecord.rest;

import com.eduflow.infra.dailyrecord.application.DailyRecordApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildDailyNoteRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildDailyNoteView;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/children/{childId}/daily-notes")
public class ChildDailyNotesResource {
    private final DailyRecordApplicationService records;

    public ChildDailyNotesResource(DailyRecordApplicationService records) {
        this.records = records;
    }

    @GetMapping
    public List<ChildDailyNoteView> list(@PathVariable("childId") long childId) {
        return records.childNotes(childId);
    }

    @PostMapping
    public ResponseEntity<ChildDailyNoteView> create(@PathVariable("childId") long childId, @Valid @RequestBody ChildDailyNoteRequest request) {
        ChildDailyNoteView note = records.addChildNote(childId, request);
        return RestResponses.created("/api/v1/children/" + childId + "/daily-notes/" + note.id(), note);
    }
}

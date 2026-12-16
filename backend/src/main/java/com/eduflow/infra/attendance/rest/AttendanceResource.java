package com.eduflow.infra.attendance.rest;

import com.eduflow.infra.attendance.application.AttendanceApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceRecordRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSessionRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSessionView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/attendance-sessions")
public class AttendanceResource {
    private final AttendanceApplicationService attendance;

    public AttendanceResource(AttendanceApplicationService attendance) {
        this.attendance = attendance;
    }

    @PostMapping
    public ResponseEntity<AttendanceSessionView> open(@Valid @RequestBody AttendanceSessionRequest request) {
        AttendanceSessionView session = attendance.open(request);
        return RestResponses.created("/api/v1/attendance-sessions/" + session.id(), session);
    }

    @GetMapping
    public List<AttendanceSessionView> search() {
        return attendance.search();
    }

    @GetMapping("/{id}")
    public AttendanceSessionView get(@PathVariable("id") long id) {
        return attendance.get(id);
    }

    @PutMapping("/{id}/records")
    public AttendanceSessionView saveRecords(
            @PathVariable("id") long id,
            @RequestBody List<@NotNull @Valid AttendanceRecordRequest> requests) {
        return attendance.saveRecords(id, requests);
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<Void> close(@PathVariable("id") long id) {
        attendance.close(id);
        return ResponseEntity.noContent().build();
    }
}

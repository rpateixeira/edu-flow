package com.eduflow.infra.dailyrecord.application;

import com.eduflow.domain.dailyrecord.DailyRecordRepository;
import com.eduflow.domain.dailyrecord.DailyRecordService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class DailyRecordApplicationService {
    private final DailyRecordService service;

    @Inject
    public DailyRecordApplicationService(DailyRecordRepository repository) {
        service = new DailyRecordService(repository);
    }

    @Transactional
    public List<DailyClassRecordView> searchClassRecords() {
        return service.classRecords().stream().map(this::view).toList();
    }

    @Transactional
    public DailyClassRecordView createClassRecord(DailyClassRecordRequest request) {
        return view(service.createClassRecord(request.classGroupId(), request.staffMemberId(), request.recordDate(),
                request.activities(), request.observations()));
    }

    @Transactional
    public List<ChildDailyNoteView> childNotes(long childId) {
        return service.childNotes(childId).stream().map(this::view).toList();
    }

    @Transactional
    public ChildDailyNoteView addChildNote(long childId, ChildDailyNoteRequest request) {
        return view(service.addChildNote(childId, request.classGroupId(), request.staffMemberId(),
                request.recordDate(), request.description()));
    }

    private DailyClassRecordView view(DailyRecordRepository.ClassRecord record) {
        return new DailyClassRecordView(record.id(), record.groupId(), record.groupName(), record.staffId(),
                record.staffName(), record.date(), record.activities(), record.observations());
    }

    private ChildDailyNoteView view(DailyRecordRepository.ChildNote note) {
        return new ChildDailyNoteView(note.id(), note.childId(), note.childName(), note.groupId(),
                note.staffId(), note.staffName(), note.date(), note.description());
    }
}

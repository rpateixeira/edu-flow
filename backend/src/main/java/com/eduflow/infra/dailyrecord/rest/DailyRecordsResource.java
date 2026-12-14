package com.eduflow.infra.dailyrecord.rest;

import com.eduflow.infra.dailyrecord.application.DailyRecordApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DailyClassRecordRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DailyClassRecordView;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/v1/daily-class-records")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DailyRecordsResource {
    @Inject
    DailyRecordApplicationService records;

    @GET
    public List<DailyClassRecordView> search() {
        return records.searchClassRecords();
    }

    @POST
    public Response create(@Valid DailyClassRecordRequest request) {
        DailyClassRecordView record = records.createClassRecord(request);
        return Response.created(URI.create("/api/v1/daily-class-records/" + record.id()))
                .entity(record)
                .build();
    }
}

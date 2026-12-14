package com.eduflow.infra.dailyrecord.rest;

import com.eduflow.infra.dailyrecord.application.DailyRecordApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildDailyNoteRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildDailyNoteView;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/v1/children/{childId}/daily-notes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ChildDailyNotesResource {
    @Inject
    DailyRecordApplicationService records;

    @GET
    public List<ChildDailyNoteView> list(@PathParam("childId") long childId) {
        return records.childNotes(childId);
    }

    @POST
    public Response create(@PathParam("childId") long childId, @Valid ChildDailyNoteRequest request) {
        ChildDailyNoteView note = records.addChildNote(childId, request);
        return Response.created(URI.create("/api/v1/children/" + childId + "/daily-notes/" + note.id()))
                .entity(note)
                .build();
    }
}

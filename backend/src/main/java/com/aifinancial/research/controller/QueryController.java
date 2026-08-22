package com.aifinancial.research.controller;

import com.aifinancial.research.dto.query.AskQuestionRequest;
import com.aifinancial.research.dto.query.QueryResponse;
import com.aifinancial.research.security.SecurityUtils;
import com.aifinancial.research.service.QueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/queries")
@RequiredArgsConstructor
@Tag(name = "Queries")
public class QueryController {

    private final QueryService queryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ask a question about uploaded reports")
    public QueryResponse ask(@Valid @RequestBody AskQuestionRequest request) {
        return queryService.ask(currentUserId(), request);
    }

    @GetMapping("/{queryId}")
    @Operation(summary = "Get an AI-generated answer with citations")
    public QueryResponse get(@PathVariable UUID queryId) {
        return queryService.get(currentUserId(), queryId);
    }

    private UUID currentUserId() {
        return SecurityUtils.requireCurrentUserId();
    }
}

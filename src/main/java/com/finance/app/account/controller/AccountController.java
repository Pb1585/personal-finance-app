package com.finance.app.account.controller;

import com.finance.app.account.dto.AccountDto;
import com.finance.app.account.service.AccountService;
import com.finance.app.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management APIs")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "Create a new account")
    public ResponseEntity<ApiResponse<AccountDto.Response>> createAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AccountDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(accountService.createAccount(userDetails.getUsername(), request), "Account created"));
    }

    @GetMapping
    @Operation(summary = "Get all accounts for the user")
    public ResponseEntity<ApiResponse<List<AccountDto.Response>>> getAccounts(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(accountService.getUserAccounts(userDetails.getUsername())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<ApiResponse<AccountDto.Response>> getAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(accountService.getAccount(userDetails.getUsername(), id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update account")
    public ResponseEntity<ApiResponse<AccountDto.Response>> updateAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody AccountDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(accountService.updateAccount(userDetails.getUsername(), id, request), "Account updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (deactivate) account")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        accountService.deleteAccount(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Account deleted"));
    }
}

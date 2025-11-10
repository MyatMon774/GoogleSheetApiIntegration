package com.googleapi.googlesheetapi.controller;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.googleapi.googlesheetapi.dto.GoogleSheetDTO;
import com.googleapi.googlesheetapi.dto.GoogleSheetResponseDTO;
import com.googleapi.googlesheetapi.services.GoogleApiService;


@RestController
public class GoogleApiController {
	
	@Autowired
	private GoogleApiService googleApiService;
	
	@GetMapping("/check")
	public String check() {
		return "check api";
	}

	
	@GetMapping("/getData")
	public Map<Object,Object> getData() throws GeneralSecurityException, IOException {
		return googleApiService.readDataFromGoogleSheet();
	}
	
	@PostMapping("/createSheet")
	public GoogleSheetResponseDTO createGoogleSheet(@RequestBody GoogleSheetDTO request) throws GeneralSecurityException, IOException {
		return googleApiService.createSheet(request);
	}

}

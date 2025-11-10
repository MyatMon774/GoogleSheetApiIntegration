package com.googleapi.googlesheetapi.services;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.googleapi.googlesheetapi.dto.GoogleSheetDTO;
import com.googleapi.googlesheetapi.dto.GoogleSheetResponseDTO;
import com.googleapi.googlesheetapi.util.GoogleApiUtil;


@Service
public class GoogleApiService {

	@Autowired
	GoogleApiUtil googleApiUtil;
	
	public Map<Object,Object> readDataFromGoogleSheet() throws GeneralSecurityException, IOException {
		// TODO Auto-generated method stub
		return googleApiUtil.getDataFromSheet();
	}

	public GoogleSheetResponseDTO createSheet(GoogleSheetDTO request) throws GeneralSecurityException, IOException {
		// TODO Auto-generated method stub
		
		return googleApiUtil.createSheet(request);
	}

}

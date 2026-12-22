package com.resumelens.analysis;

import java.util.UUID;

public class AnalysisNotFoundException extends RuntimeException{
    public AnalysisNotFoundException(UUID id) {
        System.out.println("Analysis Not found: "+id);
    }
}

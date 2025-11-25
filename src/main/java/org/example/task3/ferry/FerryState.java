package org.example.task3.ferry;

import org.example.task3.exception.CustomException;

public interface FerryState {
    void handle(Ferry ferry) throws CustomException;
    String getName();
}

package com.iispl.service;

import java.util.List;

public interface CsvLoaderService {

    LoadResult loadFromCsv(String filePath);

    class LoadResult {
        public final int          totalRows;
        public final int          inserted;
        public final int          skipped;
        public final List<String> errors;

        public LoadResult(int totalRows, int inserted,
                          int skipped, List<String> errors) {
            this.totalRows = totalRows;
            this.inserted  = inserted;
            this.skipped   = skipped;
            this.errors    = errors;
        }
    }
}
package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CollectionSheetResponse<R, T> {

    private List<R> rows;
    private T totals;

    public CollectionSheetResponse() {
    }

    public CollectionSheetResponse(List<R> rows, T totals) {
        this.rows = rows;
        this.totals = totals;
    }
}

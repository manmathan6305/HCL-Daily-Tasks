package com.hcl.jpa.books.validation;

public interface CopyCountAware {
    Integer totalCopies();

    Integer availableCopies();
}

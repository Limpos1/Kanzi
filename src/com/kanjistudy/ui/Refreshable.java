package com.kanjistudy.ui;

/** Implemented by screens that need to reload data whenever they become visible. */
public interface Refreshable {
    void refresh();
}

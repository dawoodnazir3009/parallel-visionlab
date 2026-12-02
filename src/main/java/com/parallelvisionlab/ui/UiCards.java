
package com.parallelvisionlab.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

final class UiCards {

    private UiCards() { }

    static Label label(String text, String style) {

        Label label = new Label(text);
        label.getStyleClass().add(style);
        label.setWrapText(true);

        return label;
    }

}

package application;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.ImageView;

public class AlertClass {
	public static void alert(Alert.AlertType alerttype,String title,String message) {
		//creating alert
		Alert alert = new Alert(alerttype);
		alert.setTitle(title);//title of alert
		alert.setContentText(message);//content message of alert
		alert.getDialogPane().setStyle("-fx-background-color:#9e8472");
		alert.show();//showing alert
		alert.getDialogPane().lookup(".header-panel").setStyle("-fx-background-color:#9e8472");
		alert.getDialogPane().lookupButton(ButtonType.OK).setStyle("-fx-background-color: #4c392d; -fx-text-fill: white;");
	}
}

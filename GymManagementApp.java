import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.*;

/** Provided JavaFX presentation layer. Students implement MySqlGymData, not this file. */
public class GymManagementApp extends Application {
    private static final String[] PAGES = {"Classes","Members","Trainers","Enrollments","Memberships","Payments"};
    private static final Map<String,String[]> HEADERS = Map.of(
        "Classes", new String[]{"Class","Trainer","Schedule","Capacity","Enrolled"},
        "Members", new String[]{"Member","Email","Current Plan","Status"},
        "Trainers", new String[]{"Trainer","Specialty","Contact"},
        "Enrollments", new String[]{"Member","Class","Enrollment Date","Status"},
        "Memberships", new String[]{"Plan","Duration","Price (SAR)","Benefits"},
        "Payments", new String[]{"Member","Plan","Period Start","Amount (SAR)","Date","Method"});
    private GymData data;
    private String activePage = "Classes";
    private final Map<String,TableView<String[]>> tables = new LinkedHashMap<>();
    private final StackPane content = new StackPane();
    private final Label status = new Label();

    private GymData loadMock() {
        try {
            return (GymData) Class.forName("MockGymData").getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Mock preview unavailable", ex);
        }
    }

    @Override public void start(Stage stage) {
        boolean mysql = getParameters().getRaw().contains("--mysql");
        data = mysql ? new MySqlGymData() : loadMock();
        status.setText(mysql ? "MYSQL MODE" : "MOCK DATA - NO DATABASE");
        status.getStyleClass().add("sidebar-note");
        VBox navigation = new VBox(10);
        navigation.getStyleClass().add("sidebar");
        navigation.setPrefWidth(210);
        Label brand = new Label("GYM MANAGEMENT"); brand.getStyleClass().add("brand");
        navigation.getChildren().add(brand);
        for (String page : PAGES) {
            Button button = new Button(page);
            button.getStyleClass().add("nav-button"); button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(e -> showPage(page));
            navigation.getChildren().add(button);
        }
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        navigation.getChildren().addAll(spacer,status);
        BorderPane root = new BorderPane(); root.setLeft(navigation); root.setCenter(content);
        for (String page : PAGES) createPage(page);
        showPage("Classes");
        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/gym.css")).toExternalForm());
        stage.setScene(scene); stage.setTitle("Gym Management - ICS321 JavaFX Prototype V7");
        stage.setMinWidth(850); stage.setMinHeight(540); stage.show();
    }

    private void createPage(String page) {
        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        for (int i=0; i<HEADERS.get(page).length; i++) {
            final int index = i;
            TableColumn<String[],String> col = new TableColumn<>(HEADERS.get(page)[i]);
            col.setCellValueFactory(cell -> new ReadOnlyStringWrapper(index < cell.getValue().length ? cell.getValue()[index] : ""));
            table.getColumns().add(col);
        }
        table.setPlaceholder(new Label("No records to display"));
        tables.put(page,table);
    }

    private void showPage(String page) {
        activePage = page;
        VBox body = new VBox(16); body.getStyleClass().add("page");
        Label title = new Label(page); title.getStyleClass().add("page-title");
        TableView<String[]> table = tables.get(page);
        body.getChildren().addAll(title,table); VBox.setVgrow(table,Priority.ALWAYS);
        HBox actions = new HBox(12); actions.setAlignment(Pos.CENTER_LEFT);
        switch(page) {
            case "Classes" -> actions.getChildren().add(action("View registered members",()-> {
                String name = selected("Classes",0); if(name==null)return;
                showMessage("Class: "+name+"\nRegistered members: "+String.join(", ",data.registeredMembers(name)));
            }));
            case "Members" -> actions.getChildren().add(action("View subscription history",()-> {
                String name=selected("Members",0); if(name!=null)showMessage("Subscription history for "+name+":\n\n"+String.join("\n",data.subscriptionHistory(name)));
            }));
            case "Trainers" -> actions.getChildren().add(action("View assigned classes",()-> {
                String name=selected("Trainers",0); if(name!=null)showMessage("Classes taught by "+name+":\n"+String.join("\n",data.trainerClasses(name)));
            }));
            case "Enrollments" -> {
                actions.getChildren().add(action("Enroll member",this::enroll));
                actions.getChildren().add(action("Cancel selected enrollment",this::cancel));
            }
            default -> { }
        }
        if(!actions.getChildren().isEmpty())body.getChildren().add(actions);
        content.getChildren().setAll(body);
        refresh();
    }

    private Button action(String label,Runnable work) {
        Button b=new Button(label); b.getStyleClass().add("action-button");
        b.setOnAction(e->{try {work.run();} catch(RuntimeException ex){showMessage("Operation failed: "+ex.getMessage());}});
        return b;
    }
    private String selected(String page,int index) {
        String[] row=tables.get(page).getSelectionModel().getSelectedItem();
        if(row==null){showMessage("Please select a row in "+page+" first.");return null;}
        return row[index];
    }
    private void refresh() {
        try {
            for (String page:PAGES)tables.get(page).getItems().setAll(data.rows(page));
        } catch(RuntimeException ex){showMessage("Unable to load data: "+ex.getMessage());}
    }
    private void enroll() {
        List<String> members=data.rows("Members").stream().map(r->r[0]).toList();
        List<String> classes=data.rows("Classes").stream().map(r->r[0]).toList();
        if(members.isEmpty()||classes.isEmpty()){showMessage("No members or classes available.");return;}
        ComboBox<String> memberBox=new ComboBox<>(); memberBox.getItems().addAll(members);memberBox.getSelectionModel().selectFirst();
        ComboBox<String> classBox=new ComboBox<>(); classBox.getItems().addAll(classes);classBox.getSelectionModel().selectFirst();
        GridPane form=new GridPane(); form.setHgap(12);form.setVgap(12);
        form.addRow(0,new Label("Member"),memberBox);form.addRow(1,new Label("Class"),classBox);
        Dialog<ButtonType> dialog=new Dialog<>();dialog.setTitle("New enrollment");dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if(dialog.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
        showMessage(data.enroll(memberBox.getValue(),classBox.getValue()));refresh();
    }
    private void cancel() {
        String[] row=tables.get("Enrollments").getSelectionModel().getSelectedItem();
        if(row==null){showMessage("Select an enrollment first.");return;}
        showMessage(data.cancel(row[0],row[1]));refresh();
    }
    private void showMessage(String message) {
        Alert alert=new Alert(Alert.AlertType.INFORMATION);alert.setTitle("Gym Management");alert.setHeaderText(null);
        alert.setContentText(message);alert.getDialogPane().setMinWidth(440);alert.showAndWait();
    }
    public static void main(String[] args){launch(args);}
}

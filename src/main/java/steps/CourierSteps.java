package steps;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import static io.restassured.RestAssured.given;


public class CourierSteps {


    @Step("Создание курьера с помощью ручки /api/v1/courier")
    public static Response createCourier(CourierModel courier) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }


    @Step("Логин курьера с помощью ручки /api/v1/courier/login")
    public static Response loginCourier(LoginCourierModel courier) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier/login");
    }


    @Step("Удаление курьера с помощью ручки /api/v1/courier/{id} по его id")
    public static void deleteCourierById(int courierId) {
        given()
                .log().all()
                .contentType("application/json")
                .when()
                .delete("/api/v1/courier/{id}", courierId);
    }

}

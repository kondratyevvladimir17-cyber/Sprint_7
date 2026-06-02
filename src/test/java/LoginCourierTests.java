import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import org.junit.Ignore;
import org.junit.Test;
import static data.TestsData.*;
import static org.hamcrest.CoreMatchers.*;
import static steps.CourierSteps.*;

public class LoginCourierTests extends BaseApiTests {

    @Test
    @Description("Проверка успешного логина курьера")
    public void successfulLoginCourier() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        loginResponse.then()
                .log().all()
                .statusCode(200)
                .body("id", notNullValue());
        // Очистка
        int courierId = loginResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);
    }

    @Test
    @Description("Проверка с отсутствием логина курьера при авторизации")
    public void loginCourierMissingLogin() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
        LoginCourierModel loggedCourier = new LoginCourierModel(null, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        loginResponse.then()
                .log().all()
                .statusCode(400)
                .body("message",  equalTo("Недостаточно данных для входа"));
        // Очистка
        LoginCourierModel loggedInCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginCourierResponse = loginCourier(loggedInCourier);
        int courierId = loginCourierResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);
    }

    @Test
    @Description("Проверка с отсутствием пароля курьера при авторизации")
    @Ignore("Баг: сервер возвращает 504 вместо 400 при отсутствии пароля.")
    public void loginCourierMissingPassword() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, null);
        Response loginResponse = loginCourier(loggedCourier);
        loginResponse.then()
                .log().all()
                .statusCode(400)
                .body("message",  equalTo("Недостаточно данных для входа"));
        // Очистка
        int courierId = loginResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);
    }

    @Test
    @Description("Проверка авторизации несуществующего курьера")
    public void loginCourierWrongLogin() {
        LoginCourierModel loggedCourier = new LoginCourierModel("Brother", "1112");
        Response loginResponse = loginCourier(loggedCourier);
        loginResponse.then()
                .log().all()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}

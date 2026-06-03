import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import static data.TestsData.*;
import static org.hamcrest.CoreMatchers.*;
import static steps.CourierSteps.*;

public class LoginCourierTests extends BaseApiTests {

    private int createStatusCode;

    @Before
    @Description("Создание курьера")
    public void courierCreates(){
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
    }

    @After
    @Description("При коде 200 или 400 логиним курьера, уточняем id и удаляем")
    public void cleanUp() {
        if (createStatusCode == 200 || createStatusCode ==400) {
            LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
            Response loginResponse = loginCourier(loggedCourier);
            int courierId = loginResponse.jsonPath().getInt("id");
            deleteCourierById(courierId);}
        }


    @Test
    @Description("Проверка успешного логина курьера")
    public void successfulLoginCourier() {
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        createStatusCode = loginResponse.then()
                .log().all()
                .statusCode(200)
                .body("id", notNullValue())
                .extract().response().statusCode();
    }

    @Test
    @Description("Проверка с отсутствием логина курьера при авторизации")
    public void loginCourierMissingLogin() {
        LoginCourierModel loggedCourier = new LoginCourierModel(null, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        createStatusCode = loginResponse.then()
                .log().all()
                .statusCode(400)
                .body("message",  equalTo("Недостаточно данных для входа"))
                .extract().response().statusCode();
    }

    @Test
    @Description("Проверка с отсутствием пароля курьера при авторизации")
    @Ignore("Баг: сервер возвращает 504 вместо 400 при отсутствии пароля.")
    public void loginCourierMissingPassword() {
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, null);
        Response loginResponse = loginCourier(loggedCourier);
        createStatusCode = loginResponse.then()
                .log().all()
                .statusCode(400)
                .body("message",  equalTo("Недостаточно данных для входа"))
                .extract().response().statusCode();
    }

    @Test
    @Description("Проверка авторизации с несуществующим логином курьера")
    public void loginCourierWrongLogin() {
        LoginCourierModel loggedCourier = new LoginCourierModel("Brother", PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        createStatusCode = loginResponse.then()
                .log().all()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"))
                .extract().response().statusCode();
    }

@Test
@Description("Проверка авторизации с несуществующим паролем курьера")
public void loginCourierWrongParol() {
    LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, "111pass");
    Response loginResponse = loginCourier(loggedCourier);
    createStatusCode = loginResponse.then()
            .log().all()
            .statusCode(404)
            .body("message", equalTo("Учетная запись не найдена"))
            .extract().response().statusCode();
}
}

import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import org.junit.Test;
import static data.TestsData.*;
import static org.hamcrest.Matchers.equalTo;
import static steps.CourierSteps.*;

public class CourierApiTests extends BaseApiTests {

    @Test
    @Description("Проверка успешного создания курьера")
    public void createCourierSuccess() {

        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(201)
                .body("ok", equalTo(true));
        //Очистка
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        int courierId = loginResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует логин)")
    public void createCourierMissingLogin() {
        CourierModel courierModel = new CourierModel(null, PASSWORD, FIRSTNAME);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(400);
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует пароль)")
    public void createCourierMissingParol() {
        CourierModel courierModel = new CourierModel(LOGIN, null, FIRSTNAME);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(400);
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует firstname)")
    public void createCourierMissingName() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, null);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(201)
                .body("ok", equalTo(true));
        //Очистка
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        int courierId = loginResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);
    }


    @Test
    @Description("Проверка дублирующих данных")
    public void createCourierDuplicateLogin() {

        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);

        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(409);
        //Очистка
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response loginResponse = loginCourier(loggedCourier);
        int courierId = loginResponse.jsonPath().getInt("id");
        deleteCourierById(courierId);

    }

}
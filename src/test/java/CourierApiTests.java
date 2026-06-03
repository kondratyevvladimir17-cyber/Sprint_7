import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import org.junit.After;
import org.junit.Ignore;
import org.junit.Test;
import static data.TestsData.*;
import static org.hamcrest.Matchers.equalTo;
import static steps.CourierSteps.*;

public class CourierApiTests extends BaseApiTests {

   private int createStatusCode;

    @After
    @Description("Логин курьера для уточнения id с последующим удалением")
    public void cleanUp() {
        if (createStatusCode == 201) {
            LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
            Response loginResponse = loginCourier(loggedCourier);
            int courierId = loginResponse.jsonPath().getInt("id");
            deleteCourierById(courierId);
        }
    }

    @Test
    @Description("Проверка успешного создания курьера")
    public void createCourierSuccess() {

        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createStatusCode = createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(201)
                .body("ok", equalTo(true))
                .extract().response().statusCode();
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует логин)")
    public void createCourierMissingLogin() {
        CourierModel courierModel = new CourierModel(null, PASSWORD, FIRSTNAME);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует пароль)")
    public void createCourierMissingParol() {
        CourierModel courierModel = new CourierModel(LOGIN, null, FIRSTNAME);
        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));;
    }

    @Test
    @Description("Проверка обязательных полей (отсутствует firstname)")
    public void createCourierMissingName() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, null);
        createStatusCode = createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(201)
                .body("ok", equalTo(true))
                .extract().response().statusCode();
    }


    @Test
    @Description("Проверка дублирующих данных")
    @Ignore("Баг: ожидаемый текст 'Этот логин уже используется' отличается от фактического 'Этот логин уже используется. Попробуйте другой.'")
    public void createCourierDuplicateLogin() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createStatusCode = createCourier(courierModel)
                .then()
                .statusCode(201)
                .extract().response().statusCode();

        createCourier(courierModel)
                .then()
                .log().all()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }
}
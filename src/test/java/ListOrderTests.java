import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import model.OrderModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.util.List;
import static data.TestsData.*;
import static org.hamcrest.CoreMatchers.notNullValue;
import static steps.CourierSteps.*;
import static steps.OrderSteps.*;

public class ListOrderTests extends BaseApiTests {

    private String currentTrack;
    private int courierId;

    @Before
    @Description("Создание курьера, логин и создание заказа, с последующим уточнение track")
    public void courierCreates() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response logCourier = loginCourier(loggedCourier);
        courierId = logCourier.jsonPath().getInt("id");
        OrderModel orderModel = new OrderModel(
                "Maria", "France", "Voronin st., 14", 4,
                "+7 999 355 35 35", 5, "2020-06-06",
                "Go champ", List.of("BLACK"));
        Response createOrders = createOrder(orderModel);
        currentTrack = createOrders.jsonPath().getString("track");
    }

    @Test
    @Description("Проверка успешного получения списка заказа")
    public void getListOrder() {
        Response orderList = getOrdersList();
        orderList.then()
                .log().all()
                .statusCode(200)
                .body("orders", notNullValue());
    }

    @After
    @Description("Отмена заказа с последующим удалением курьера")
    public void cleanUp() {
        if (currentTrack != null) {
            cancelOrder(currentTrack);
            currentTrack = null;
        }

        if (courierId != 0) {
            deleteCourierById(courierId);
            courierId = 0;
        }
    }
}

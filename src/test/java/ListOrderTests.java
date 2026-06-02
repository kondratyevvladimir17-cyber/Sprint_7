import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierModel;
import model.OrderModel;
import org.junit.Test;
import java.util.List;
import static data.TestsData.*;
import static org.hamcrest.CoreMatchers.notNullValue;
import static steps.CourierSteps.*;
import static steps.OrderSteps.*;

public class ListOrderTests extends BaseApiTests {

    @Test
    @Description("Проверка успешного получения списка заказа" )
    public void getListOrder() {
        CourierModel courierModel = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courierModel);
        LoginCourierModel loggedCourier = new LoginCourierModel(LOGIN, PASSWORD);
        Response logCourier = loginCourier(loggedCourier);
        int courierId = logCourier.jsonPath().getInt("id");
        OrderModel orderModel = new OrderModel(
                "Maria", "France", "Voronin st., 14", 4,
                "+7 999 355 35 35", 5, "2020-06-06",
                "Go champ", List.of("BLACK"));
        Response createOrders = createOrder(orderModel);
        Response orderList = getOrdersList();
        orderList.then()
                .log().all()
                .statusCode(200)
                .body("orders", notNullValue());
        //Отмена заказа и удаление курьера
        String track = createOrders.jsonPath().getString("track");
        cancelOrder(track);
        deleteCourierById(courierId);
    }
}

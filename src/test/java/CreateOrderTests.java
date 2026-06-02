import io.qameta.allure.Description;
import io.restassured.response.Response;
import model.OrderModel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import java.util.List;
import static org.hamcrest.CoreMatchers.notNullValue;
import static steps.OrderSteps.cancelOrder;
import static steps.OrderSteps.createOrder;

@RunWith(Parameterized.class)
public class CreateOrderTests extends BaseApiTests {
    private final List<String> color;

    public CreateOrderTests(List<String> color) {
        this.color = color;
    }
    @Parameterized.Parameters
    public static Object[][] getColors() {
        return new Object[][] {
                {List.of("BLACK")},
                {List.of("GREY")},
                {List.of("BLACK", "GREY")},
                {null}
        };
    }
    @Test
    @Description("Проверка успешного создания списка заказа" )
    public void createOrderCourier() {
        // Создаём модель заказа с текущими параметрами цвета
        OrderModel orderModel = new OrderModel(
                "Maks", "Maybe", "Rusanov st., 142", 4,
                "+7 800 355 35 35", 5, "2020-06-06",
                "Go champ", color);
        Response createResponse = createOrder(orderModel);
        createResponse.then()
                .log().all()
                .statusCode(201)
                .body("track", notNullValue()); // Проверяем, что track присутствует и не null
        //Отменяем заказ
        String track = createResponse.jsonPath().getString("track");
        System.out.println("track: " + track);
        cancelOrder(track);
    }
}
package steps;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.OrderModel;

import static io.restassured.RestAssured.given;

public class OrderSteps {


    @Step("Создание заказа с помощью ручки /api/v1/orders")
    public static Response createOrder(OrderModel order) {
        return given()
                .log().all()
                .contentType("application/json")
                .body(order)
                .when()
                .post("/api/v1/orders");
    }


    @Step("Удаление заказа с помощью ручки /api/v1/orders/cancel")
    public static Response cancelOrder(String track) {
        return given()
                .contentType("application/json")
                .body("{\"track\": " + track + "}")
                .when()
                .put("/api/v1/orders/cancel");
    }

    @Step("Удаление заказа с помощью ручки /api/v1/orders")
    public static Response getOrdersList() {
        return given()
                .contentType("application/json")
                .when()
                .get("/api/v1/orders");
    }
}
package reqres;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GetSingleResourceTests {

    // Базовый тест на успешный запрос + проверка статус-кода
    @Test
    public void getSingleResourceSuccess() {
        Response response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown/2")
                .andReturn();

        response.prettyPrint();
        assertEquals(200, response.getStatusCode());
    }

    // Проверка структуры JSON ответа и значений
    @Test
    public void testJsonStructureAndValues() {
        JsonPath response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown/2")
                .jsonPath();
        response.prettyPrint();

        Assertions.assertNotNull(response.get("data"), "Data object should not be null");
        Assertions.assertNotNull(response.get("support"), "Support objects should not be null");

        Assertions.assertEquals(2, response.getInt("data.id"));
        Assertions.assertEquals("fuchsia rose", response.getString("data.name"));
        Assertions.assertEquals(2001, response.getInt("data.year"));
        Assertions.assertEquals("#C74375", response.getString("data.color"));
        Assertions.assertEquals("17-2031", response.getString("data.pantone_value"));
    }

    // Проверка заголовков ответа
    @Test
    public void testResponseHeaders() {
        ValidatableResponse validatableResponse = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown/2")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"))
                .header("Server", notNullValue());

        Response response = validatableResponse.extract().response();
        response.prettyPrint();
    }

    // Проверка наличия обязательных ключей в JSON
    @Test
    public void testRequiredJsonKeys() {
        ValidatableResponse validatableResponse = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown/2")
                .then()
                .statusCode(200)
                .body("$", hasKey("data"))
                .body("$", hasKey("support"))
                .body("data.id", notNullValue())
                .body("data.name", notNullValue())
                .body("data.year", notNullValue())
                .body("data.color", notNullValue())
                .body("data.pantone_value", notNullValue());

        Response response = validatableResponse.extract().response();
        response.prettyPrint();
    }

    // Негативный тест - несуществующий ресурс
    @Test
    public void getSingleResourceNotFound() {
        ValidatableResponse validatableResponse = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .get("https://reqres.in/api/unknown/23")
                .then()
                .statusCode(404)
                .body("size()", equalTo(0));

        Response response = validatableResponse.extract().response();
        response.prettyPrint();

    }
}

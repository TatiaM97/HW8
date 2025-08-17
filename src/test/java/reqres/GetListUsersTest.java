package reqres;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasKey;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GetListUsersTest {
    @Test
    public void getListUsers() {
        Response response = RestAssured
                .get("https://reqres.in/api/users?page=2")
                .andReturn();
        response.prettyPrint();
    }

    @Test
    public void getListUsersWithParam() {
        ValidatableResponse response = RestAssured
                .given()
                .header("x-api-key", "reqres-free-v1")
                .queryParam("page", "1")
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
        System.out.println("Content-Type: " + response.extract().header("Content-Type"));
        System.out.println("Response: \n" + response.extract().asPrettyString());
    }

    @Test
    public void getListUsersWithParamInMap() {
        Map<String, String> params = new HashMap<>();
        params.put("page", "2");

        Response response = RestAssured
                .given()
                .queryParams(params)
                .get("https://reqres.in/api/users")
                .andReturn();
        response.prettyPrint();
    }

    @Test
    public void getListUsersStatusCode() {
        Response response = RestAssured
                .get("https://reqres.in/api/users?page=2")
                .andReturn();
        response.prettyPrint();

        int statusCode = response.getStatusCode();
        System.out.println("Status code: " + statusCode);

        assertEquals(200, statusCode, "Unexpected status code: expected - 200, but was " + statusCode);
    }

    @Test
    public void testParseJson() {
        JsonPath response = RestAssured
                .given()
                .get("https://reqres.in/api/users?page=2")
                .jsonPath();
        response.prettyPrint();

        Assertions.assertEquals("2", response.get("page").toString());
        Assertions.assertEquals("6", response.get("per_page").toString());
        Assertions.assertEquals("12", response.get("total").toString());
        Assertions.assertEquals("2", response.get("total_pages").toString());
        Assertions.assertNotEquals(0, response.get("data").toString().length());
        Assertions.assertEquals("7", response.get("data[0].id").toString());
    }

    @Test
    public void testJsonKey() {
        Response response = RestAssured
                .get("https://reqres.in/api/users?page=2")
                .andReturn();
        response.prettyPrint();

        String[] expectedKeys = {"page", "per_page", "total", "total_pages", "data", "support"};
        for (String expectedKey: expectedKeys) {
            response.then().assertThat().body("$", hasKey(expectedKey));
        }
    }
}

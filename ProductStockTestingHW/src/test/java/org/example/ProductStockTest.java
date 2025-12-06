package org.example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Disabled;
import static org.junit.jupiter.api.Assertions.*;

public class ProductStockTest {
    private ProductStock productStock;

    @BeforeAll
    public static void beforeAll(){
        System.out.println("ProductStock before all");
    }

    @BeforeEach
    public void setUp() {
        productStock = new ProductStock("1", "1", 10, 3, 100);
    }

    @AfterEach
    public void afterEachTest(){
        System.out.println("ProductStock after each test");
    }

    @AfterAll
    public static void afterAll(){
        System.out.println("All ProductStock tests passed");
    }


    //Constructor Test

    @DisplayName("Constructor: Valid construction should initialize fields correctly")
    @Tag("Sanity")
    @Test
    public void testValidConstructor() {
        ProductStock ps = new ProductStock("AProduct", "Loc1", 5, 1, 50);
        assertEquals("AProduct", ps.getProductId());
        assertEquals("Loc1", ps.getLocation());
        assertEquals(5, ps.getOnHand());
        assertEquals(0, ps.getReserved());
        assertEquals(1, ps.getReorderThreshold());
        assertEquals(50, ps.getMaxCapacity());
    }

    @DisplayName("Constructor: Invalid productId")
    @Test
    public void testConstructorInvalidProductId() {
        assertThrows(IllegalArgumentException.class, () -> new ProductStock(null, "Loc1", 5, 1, 50));
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("  ", "Loc1", 5, 1, 50));
    }

    @DisplayName("Constructor: Invalid location")
    @Test
    public void testConstructorInvalidLocation() {
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", null, 5, 1, 50));
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "  ", 5, 1, 50));
    }
    @DisplayName("Constructor: Negative values")
    @Test
    public void testConstructorInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "Loc1", -1, 1, 50));
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "Loc1", 5, -3, 50));
    }

    @DisplayName("Constructor: initialOnHand > maxCapacity")
    @Test
    public void testConstructorInitialOnHandTooLarge() {
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "Loc1", 20, 1, 10));
    }
    @DisplayName("Constructor: invalid maxCapacity")
    @Test
    public void testConstructorInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "Loc1", 5, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ProductStock("P1", "Loc1", 5, 1, -10));
    }

    //Change Location Tests
    @DisplayName("changeLocation: valid update")
    @Tag("sanity")
    @Test
    public void testChangeLocationValid(){
        productStock.changeLocation("NewLocation");
        assertEquals("NewLocation", productStock.getLocation());
    }

    @DisplayName("changeLocation: null location should fail")
    @Test
    public void testChangeLocationNull(){
        assertThrows(IllegalArgumentException.class, () -> productStock.changeLocation(null));
    }
    @DisplayName("changeLocation: blank location should fail")
    @Test
    public void testChangeLocationBlank(){
        assertThrows(IllegalArgumentException.class, () -> productStock.changeLocation("  "));
    }

    //Add Stock Tests
    @DisplayName("addStock: valid amount increases onHand")
    @Tag("regression")
    @Test
    public void testAddStockValid(){
        productStock.addStock(10);
        assertEquals(20, productStock.getOnHand());
    }
    @DisplayName("addStock: amount = 0 should fail")
    @Test
    public void testAddStockZero(){
        assertThrows(IllegalArgumentException.class, () -> productStock.addStock(0));
    }
    @DisplayName("addStock: negative amount should fail")
    @Test
    public void testAddStockNegative(){
        assertThrows(IllegalArgumentException.class, () -> productStock.addStock(-10));
    }
    @DisplayName("addStock: exceeding maxCapacity should fail")
    @Test
    public void testAddStockExceedsCapacity(){
        assertThrows(IllegalStateException.class, () -> productStock.addStock(100));
    }

    //Remove Damaged Tests
    @DisplayName("removeDamaged: valid amount reduces onHand")
    @Test
    public void testRemoveDamagedValid(){
        productStock.removeDamaged(5);
        assertEquals(5, productStock.getOnHand());
    }
    @DisplayName("removeDamaged: amount = 0 should fail")
    @Test
    public void testRemoveDamagedZero(){
        assertThrows(IllegalArgumentException.class, () -> productStock.removeDamaged(0));
    }
    @DisplayName("removeDamaged: negative amount should fail")
    @Test
    public void testRemoveDamagedNegative(){
        assertThrows(IllegalArgumentException.class, () -> productStock.removeDamaged(-1));
    }
    @DisplayName("removeDamaged: removing more than onHand should fail")
    @Test
    public void testRemoveDamagedMoreThanOnHand(){
        assertThrows(IllegalStateException.class, () -> productStock.removeDamaged(50));
    }
    @DisplayName("removeDamaged: reserved adjusts when exceeding onHand")
    @Test
    public void testRemoveDamagedAdjustsReserved(){
        productStock.reserve(8);
        productStock.removeDamaged(7);
        assertEquals(3, productStock.getReserved());
        assertEquals(3, productStock.getOnHand());
    }

    //Reserve Tests
    @DisplayName("reserve: valid amount increases reserved")
    @Test
    public void testReserveValid(){
        productStock.reserve(4);
        assertEquals(4, productStock.getReserved());
        assertEquals(6, productStock.getAvailable());
    }
    @DisplayName("reserve: amount = 0 should fail")
    @Test
    public void testReserveZero(){
        assertThrows(IllegalArgumentException.class, () -> productStock.reserve(0));
    }
    @DisplayName("reserve: negative amount should fail")
    @Test
    public void testReserveNegative(){
        assertThrows(IllegalArgumentException.class, () -> productStock.reserve(-5));
    }
    @DisplayName("reserve: more than available should fail")
    @Test
    public void testReserveMoreThanAvailable(){
        assertThrows(IllegalStateException.class, () -> productStock.reserve(11));
    }

    //Release Reservation Tests
    @DisplayName("releaseReservation: valid release updates reserved")
    @Test
    public void testReleaseReservationValid(){
        productStock.reserve(5);
        productStock.releaseReservation(3);
        assertEquals(2, productStock.getReserved());
        assertEquals(8, productStock.getAvailable());
    }
    @DisplayName("releaseReservation: amount = 0 should fail")
    @Test
    public void testReleaseReservationZero(){
        productStock.reserve(5);
        assertThrows(IllegalArgumentException.class,  () -> productStock.releaseReservation(0));
    }
    @DisplayName("releaseReservation: negative amount should fail")
    @Test
    public void testReleaseReservationNegative(){
        productStock.reserve(5);
        assertThrows(IllegalArgumentException.class,  () -> productStock.releaseReservation(-2));
    }
    @DisplayName("releaseReservation: releasing more than reserved should fail")
    @Test
    public void testReleaseReservationMoreThanReserved(){
        productStock.reserve(5);
        assertThrows(IllegalStateException.class, () -> productStock.releaseReservation(10));
    }

    //Ship Reserved Tests
    @DisplayName("shipReserved: valid shipping updates both fields")
    @Test
    public void testShipReservedValid(){
        productStock.reserve(6);
        productStock.shipReserved(4);
        assertEquals(2, productStock.getReserved());
        assertEquals(6, productStock.getOnHand());
    }
    @DisplayName("shipReserved: amount = 0 should fail")
    @Test
    public void testShipReservedZero(){
        productStock.reserve(3);
        assertThrows(IllegalArgumentException.class,  () -> productStock.shipReserved(0));
    }
    @DisplayName("shipReserved: negative amount should fail")
    @Test
    public void testShipReservedNegative(){
        productStock.reserve(3);
        assertThrows(IllegalArgumentException.class,  () -> productStock.shipReserved(-2));
    }
    @DisplayName("shipReserved: cannot ship more than reserved")
    @Test
    public void testShipReservedMoreThanReserved(){
        productStock.reserve(3);
        assertThrows(IllegalStateException.class, () -> productStock.shipReserved(5));
    }
    @DisplayName("shipReserved: cannot ship more than onHand")
    @Test
    public void testShipReservedMoreThanOnHand(){
        productStock.reserve(10);
        assertThrows(IllegalStateException.class, () -> productStock.shipReserved(15));
    }


    //Is Reorder Needed Tests
    @DisplayName("isReorderNeeded: available < threshold => true")
    @Test
    public void testReorderNeededTrue(){
        productStock.reserve(8);
        assertTrue(productStock.isReorderNeeded());
    }
    @DisplayName("isReorderNeeded: available >= threshold => false")
    @Test
    public void testReorderNeededFalse(){
        productStock.reserve(5);
        assertFalse(productStock.isReorderNeeded());
    }
    @DisplayName("isReorderNeeded: initial state => false")
    @Timeout(2)
    @Test
    public void testReorderNeededFalseInitialState(){
        assertFalse(productStock.isReorderNeeded());
    }


    //Update Reorder Threshold Tests
    @DisplayName("updateReorderThreshold: valid update")
    @Test
    public void testUpdateReorderThresholdValid(){
        productStock.updateReorderThreshold(5);
        assertEquals(5, productStock.getReorderThreshold());
    }
    @DisplayName("updateReorderThreshold: negative should fail")
    @Test
    public void testUpdateReorderThresholdNegative(){
        assertThrows(IllegalArgumentException.class,  () -> productStock.updateReorderThreshold(-1));
    }
    @DisplayName("updateReorderThreshold: exceeds capacity should fail")
    @Test
    public void testUpdateReorderThresholdExceedsCapacity(){
        assertThrows(IllegalArgumentException.class, () -> productStock.updateReorderThreshold(200));
    }

    // Update Max Capacity tests
    @DisplayName("updateMaxCapacity: valid update")
    @Test
    public void testUpdateMaxCapacityValid(){
        productStock.updateMaxCapacity(150);
        assertEquals(150, productStock.getMaxCapacity());
    }
    @DisplayName("updateMaxCapacity: zero or negative should fail")
    @Test
    public void testUpdateMaxCapacityInvalid(){
        assertThrows(IllegalArgumentException.class,  () -> productStock.updateMaxCapacity(0));
        assertThrows(IllegalArgumentException.class,  () -> productStock.updateMaxCapacity(-20));
    }
    @DisplayName("updateMaxCapacity: less than onHand should fail")
    @Test
    public void testUpdateMaxCapacityLessThanOnHand(){
        assertThrows(IllegalStateException.class, () -> productStock.updateMaxCapacity(5));
    }
    @DisplayName("updateMaxCapacity: adjusts reorderThreshold if needed")
    @Test
    public void testUpdateMaxCapacityAdjustsThreshold(){
        productStock.updateReorderThreshold(50);
        productStock.updateMaxCapacity(20);
        assertEquals(20, productStock.getReorderThreshold());
    }

    //Disabled Test
    @Disabled("Feature not implemented yet")
    @Test
    public void testFutureFeature() {
        // placeholder for future test
    }

    //Nested test
    @Nested
    @DisplayName("When productStock is first initialized")
    class InitialStateTests {
        @Test
        public void testInitialOnHand(){
            assertEquals(10, productStock.getOnHand());
        }
        @Test
        public void testInitialReserved(){
            assertEquals(0, productStock.getReserved());
        }
    }
}

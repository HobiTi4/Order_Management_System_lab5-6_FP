package models

import org.scalatest.funsuite.AnyFunSuite

class StoreTest extends AnyFunSuite {

  val p1 = Product("p1", "TV", BigDecimal(500), Category("c1", "Tech"))
  val c1 = Client("cl1", "Ivan", BigDecimal(100))
  val o1 = Order("o1", "cl1", List.empty, Pending)

  val emptyStore = new Store(List.empty, List.empty, List.empty)

  test("addProduct should create new Store with added product") {
    val newStore = emptyStore.addProduct(p1)
    assert(newStore.products.contains(p1))
    assert(emptyStore.products.isEmpty)
  }

  test("registerClient should add client") {
    val newStore = emptyStore.registerClient(c1)
    assert(newStore.clients.contains(c1))
  }

  test("addOrder should add order") {
    val newStore = emptyStore.addOrder(o1)
    assert(newStore.orders.contains(o1))
  }

  test("updateClient should replace existing client with same ID") {
    val storeWithClient = emptyStore.registerClient(c1)

    val updatedC1 = c1.copy(balance = BigDecimal(999))

    val updatedStore = storeWithClient.updateClient(updatedC1)

    assert(updatedStore.clients.length == 1)
    assert(updatedStore.clients.head.balance == BigDecimal(999))

    assert(storeWithClient.clients.head.balance == BigDecimal(100))
  }
}
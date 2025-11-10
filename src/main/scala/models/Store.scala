package models

class Store(
             val products: List[Product],
             val clients: List[Client],
             val orders: List[Order]
           ) {
  def addProduct(product: Product): Store = new Store(products :+ product, clients, orders)
  def registerClient(client: Client): Store = new Store(products, clients :+ client, orders)

  def updateClient(updatedClient: Client): Store = {
    new Store(products, clients.map(c => if (c.id == updatedClient.id) updatedClient else c), orders)
  }
  def addOrder(order: Order): Store = new Store(products, clients, orders :+ order)
}
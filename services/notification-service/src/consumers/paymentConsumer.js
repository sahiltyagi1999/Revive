const { Kafka } = require("kafkajs");
const { env } = require("../config/env");

function createPaymentConsumer({ mailer }) {
  const kafka = new Kafka({ clientId: "notification-service", brokers: env.kafkaBrokers });
  const consumer = kafka.consumer({ groupId: "notification-service" });

  return {
    // Observer pattern: this service observes payment.events and performs side effects outside the payment flow.
    async start() {
      await consumer.connect();
      await consumer.subscribe({ topic: env.kafkaTopic, fromBeginning: false });
      await consumer.run({
        eachMessage: async ({ message }) => {
          const event = JSON.parse(message.value.toString());
          if (event.eventType === "PAYMENT_VERIFIED" || event.eventType === "PAYMENT_CAPTURED") {
            await mailer.sendPaymentReceipt(event);
          }
        }
      });
      console.log(`notification-service consuming ${env.kafkaTopic}`);
    },
    async stop() {
      await consumer.disconnect();
    }
  };
}

module.exports = { createPaymentConsumer };


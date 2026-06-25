const express = require("express");
const { env } = require("./config/env");
const { createMailer } = require("./mail/mailer");
const { createPaymentConsumer } = require("./consumers/paymentConsumer");
const { healthRouter } = require("./routes/health");

const app = express();
app.use(express.json());
app.use("/", healthRouter());

const mailer = createMailer();
const consumer = createPaymentConsumer({ mailer });

const server = app.listen(env.port, async () => {
  console.log(`notification-service listening on ${env.port}`);
  try {
    await consumer.start();
  } catch (error) {
    console.error("failed to start kafka consumer", error);
  }
});

async function shutdown() {
  await consumer.stop().catch(() => undefined);
  server.close(() => process.exit(0));
}

process.on("SIGINT", shutdown);
process.on("SIGTERM", shutdown);


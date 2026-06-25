require("dotenv").config();

const env = {
  port: Number(process.env.PORT || 8090),
  kafkaBrokers: (process.env.KAFKA_BROKERS || "localhost:9092").split(","),
  kafkaTopic: process.env.KAFKA_TOPIC || "payment.events",
  gmailUser: process.env.GMAIL_USER || "",
  gmailAppPassword: process.env.GMAIL_APP_PASSWORD || "",
  mailFrom: process.env.MAIL_FROM || "Refurb Laptop Store"
};

module.exports = { env };


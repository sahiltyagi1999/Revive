const nodemailer = require("nodemailer");
const { env } = require("../config/env");

function createMailer() {
  if (!env.gmailUser || !env.gmailAppPassword) {
    return {
      async sendPaymentReceipt(event) {
        console.log("mail dry-run", {
          to: event.userEmail,
          orderId: event.orderId,
          amount: event.amount
        });
      }
    };
  }

  const transporter = nodemailer.createTransport({
    service: "gmail",
    auth: {
      user: env.gmailUser,
      pass: env.gmailAppPassword
    }
  });

  return {
    async sendPaymentReceipt(event) {
      if (!event.userEmail) {
        console.warn("payment event has no userEmail, skipping mail", event.orderId);
        return;
      }

      await transporter.sendMail({
        from: env.mailFrom,
        to: event.userEmail,
        subject: "Payment received for your refurbished laptop order",
        text: [
          "Thanks for shopping with Refurb Laptop Store.",
          "",
          `Order: ${event.orderId}`,
          `Payment: ${event.razorpayPaymentId}`,
          `Amount: ${event.currency} ${event.amount}`,
          "",
          "We have received your payment and will start preparing the device."
        ].join("\n")
      });
    }
  };
}

module.exports = { createMailer };


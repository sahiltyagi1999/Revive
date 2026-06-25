const express = require("express");

function healthRouter() {
  const router = express.Router();
  router.get("/health", (req, res) => {
    res.json({ status: "healthy", service: "notification-service" });
  });
  return router;
}

module.exports = { healthRouter };


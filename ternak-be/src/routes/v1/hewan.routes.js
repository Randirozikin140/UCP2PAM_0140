const express = require("express");
const router = express.Router();
const hewanController = require("../../controllers/hewan.controller");
const authMiddleware = require("../../middlewares/auth.middleware");
const authorize = require("../../middlewares/authorize.middleware");

router.use(authMiddleware);

router.get("/", hewanController.getMany);
router.get("/:id", hewanController.getOne);
router.post("/", hewanController.create);
router.put("/:id", hewanController.update);
router.delete("/:id", authorize("admin"), hewanController.remove);

module.exports = router;

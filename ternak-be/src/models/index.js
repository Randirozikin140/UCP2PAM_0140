const sequelize = require("../config/database");
const Account = require("./Account.model");
const Katalog = require("./Katalog.model")(sequelize);

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Katalog = Katalog;

const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log("Database Connected...");

    await sequelize.sync();
    console.log("Database Syncronized!");
  } catch (error) {
    console.error("Connection Error:", error);
  }
};

module.exports = { db, connectDB };

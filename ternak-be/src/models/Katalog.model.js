const { DataTypes } = require("sequelize");

module.exports = (sequelize) => {
  const Katalog = sequelize.define(
    "Katalog",
    {
      id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
      },
      nama: {
        type: DataTypes.STRING,
        allowNull: false,
      },
      jenis: {
        type: DataTypes.STRING,
        allowNull: false,
      },
      tanggal_lahir: {
        type: DataTypes.DATEONLY,
        allowNull: true,
      },
      harga: {
        type: DataTypes.INTEGER,
        allowNull: false,
      },
      status: {
        type: DataTypes.ENUM("tersedia", "terjual"),
        allowNull: false,
        defaultValue: "tersedia",
      },
    },
    {
      tableName: "katalog",
      timestamps: true,
    },
  );

  return Katalog;
};

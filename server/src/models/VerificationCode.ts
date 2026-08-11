import { DataTypes, Model, Optional } from 'sequelize';
import sequelize from '../config/database';

interface VerificationCodeAttributes {
  id: number;
  phone: string;
  code: string;
  expires_at: Date;
  used: boolean;
  created_at?: Date;
}

interface VerificationCodeCreationAttributes
  extends Optional<VerificationCodeAttributes, 'id' | 'used' | 'created_at'> {}

class VerificationCode
  extends Model<VerificationCodeAttributes, VerificationCodeCreationAttributes>
  implements VerificationCodeAttributes
{
  public id!: number;
  public phone!: string;
  public code!: string;
  public expires_at!: Date;
  public used!: boolean;
  public readonly created_at!: Date;
}

VerificationCode.init(
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    phone: {
      type: DataTypes.STRING(20),
      allowNull: false,
    },
    code: {
      type: DataTypes.STRING(6),
      allowNull: false,
    },
    expires_at: {
      type: DataTypes.DATE,
      allowNull: false,
    },
    used: {
      type: DataTypes.BOOLEAN,
      defaultValue: false,
    },
  },
  {
    sequelize,
    tableName: 'verification_codes',
    timestamps: true,
    createdAt: 'created_at',
    updatedAt: false,
    indexes: [
      {
        fields: ['phone', 'code'],
      },
      {
        fields: ['phone', 'created_at'],
      },
    ],
  },
);

export default VerificationCode;

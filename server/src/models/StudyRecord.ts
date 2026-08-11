import { DataTypes, Model, Optional } from 'sequelize';
import sequelize from '../config/database';
import User from './User';

interface StudyRecordAttributes {
  id: number;
  user_id: number;
  study_date: string;
  new_words: number;
  reviewed_words: number;
  correct_rate: number | null;
  study_seconds: number;
}

interface StudyRecordCreationAttributes extends Optional<StudyRecordAttributes, 'id'> {}

class StudyRecord
  extends Model<StudyRecordAttributes, StudyRecordCreationAttributes>
  implements StudyRecordAttributes
{
  public id!: number;
  public user_id!: number;
  public study_date!: string;
  public new_words!: number;
  public reviewed_words!: number;
  public correct_rate!: number | null;
  public study_seconds!: number;
}

StudyRecord.init(
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    user_id: {
      type: DataTypes.INTEGER,
      allowNull: false,
      references: { model: User, key: 'id' },
    },
    study_date: {
      type: DataTypes.DATEONLY,
      allowNull: false,
    },
    new_words: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
    reviewed_words: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
    correct_rate: {
      type: DataTypes.FLOAT,
      allowNull: true,
    },
    study_seconds: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
  },
  {
    sequelize,
    tableName: 'study_records',
    timestamps: false,
    indexes: [
      {
        unique: true,
        fields: ['user_id', 'study_date'],
      },
    ],
  },
);

StudyRecord.belongsTo(User, { foreignKey: 'user_id' });
User.hasMany(StudyRecord, { foreignKey: 'user_id' });

export default StudyRecord;

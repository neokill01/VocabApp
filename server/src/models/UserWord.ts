import { DataTypes, Model, Optional } from 'sequelize';
import sequelize from '../config/database';
import User from './User';
import Word from './Word';

interface UserWordAttributes {
  id: number;
  user_id: number;
  word_id: number;
  status: 'new' | 'learning' | 'review' | 'mastered';
  ease_factor: number;
  interval_days: number;
  next_review_at: Date | null;
  review_count: number;
  correct_count: number;
  last_reviewed_at: Date | null;
}

interface UserWordCreationAttributes
  extends Optional<
    UserWordAttributes,
    'id' | 'status' | 'ease_factor' | 'interval_days' | 'review_count' | 'correct_count'
  > {}

class UserWord
  extends Model<UserWordAttributes, UserWordCreationAttributes>
  implements UserWordAttributes
{
  public id!: number;
  public user_id!: number;
  public word_id!: number;
  public status!: 'new' | 'learning' | 'review' | 'mastered';
  public ease_factor!: number;
  public interval_days!: number;
  public next_review_at!: Date | null;
  public review_count!: number;
  public correct_count!: number;
  public last_reviewed_at!: Date | null;
}

UserWord.init(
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
    word_id: {
      type: DataTypes.INTEGER,
      allowNull: false,
      references: { model: Word, key: 'id' },
    },
    status: {
      type: DataTypes.ENUM('new', 'learning', 'review', 'mastered'),
      defaultValue: 'new',
    },
    ease_factor: {
      type: DataTypes.FLOAT,
      defaultValue: 2.5,
    },
    interval_days: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
    next_review_at: {
      type: DataTypes.DATE,
      allowNull: true,
    },
    review_count: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
    correct_count: {
      type: DataTypes.INTEGER,
      defaultValue: 0,
    },
    last_reviewed_at: {
      type: DataTypes.DATE,
      allowNull: true,
    },
  },
  {
    sequelize,
    tableName: 'user_words',
    timestamps: false,
    indexes: [
      {
        unique: true,
        fields: ['user_id', 'word_id'],
      },
    ],
  },
);

// 关联关系
UserWord.belongsTo(User, { foreignKey: 'user_id' });
UserWord.belongsTo(Word, { foreignKey: 'word_id' });
User.hasMany(UserWord, { foreignKey: 'user_id' });

export default UserWord;

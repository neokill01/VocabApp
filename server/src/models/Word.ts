import { DataTypes, Model, Optional } from 'sequelize';
import sequelize from '../config/database';

interface WordAttributes {
  id: number;
  word: string;
  phonetic: string | null;
  meaning_cn: string;
  example_en: string | null;
  example_cn: string | null;
  difficulty: number;
  category: string | null;
}

interface WordCreationAttributes extends Optional<WordAttributes, 'id'> {}

class Word extends Model<WordAttributes, WordCreationAttributes> implements WordAttributes {
  public id!: number;
  public word!: string;
  public phonetic!: string | null;
  public meaning_cn!: string;
  public example_en!: string | null;
  public example_cn!: string | null;
  public difficulty!: number;
  public category!: string | null;
}

Word.init(
  {
    id: {
      type: DataTypes.INTEGER,
      autoIncrement: true,
      primaryKey: true,
    },
    word: {
      type: DataTypes.STRING(100),
      allowNull: false,
    },
    phonetic: {
      type: DataTypes.STRING(100),
      allowNull: true,
    },
    meaning_cn: {
      type: DataTypes.TEXT,
      allowNull: false,
    },
    example_en: {
      type: DataTypes.TEXT,
      allowNull: true,
    },
    example_cn: {
      type: DataTypes.TEXT,
      allowNull: true,
    },
    difficulty: {
      type: DataTypes.TINYINT,
      defaultValue: 1,
      validate: {
        min: 1,
        max: 5,
      },
    },
    category: {
      type: DataTypes.STRING(50),
      allowNull: true,
    },
  },
  {
    sequelize,
    tableName: 'words',
    timestamps: false,
  },
);

export default Word;

import sequelize from './database';
import Word from '../models/Word';

// 示例单词数据
const sampleWords = [
  {
    word: 'abandon',
    phonetic: '/əˈbændən/',
    meaning_cn: 'v. 放弃；抛弃',
    example_en: 'He abandoned his plan to travel abroad.',
    example_cn: '他放弃了出国旅行的计划。',
    difficulty: 2,
    category: 'CET4',
  },
  {
    word: 'ability',
    phonetic: '/əˈbɪləti/',
    meaning_cn: 'n. 能力；才能',
    example_en: 'She has the ability to solve complex problems.',
    example_cn: '她有解决复杂问题的能力。',
    difficulty: 1,
    category: 'CET4',
  },
  {
    word: 'absorb',
    phonetic: '/əbˈzɔːrb/',
    meaning_cn: 'v. 吸收；吸引',
    example_en: 'Plants absorb water through their roots.',
    example_cn: '植物通过根部吸收水分。',
    difficulty: 2,
    category: 'CET4',
  },
  {
    word: 'academic',
    phonetic: '/ˌækəˈdemɪk/',
    meaning_cn: 'adj. 学术的；学院的 n. 学者',
    example_en: 'She pursued an academic career in physics.',
    example_cn: '她从事物理学的学术生涯。',
    difficulty: 2,
    category: 'CET4',
  },
  {
    word: 'accelerate',
    phonetic: '/əkˈseləreɪt/',
    meaning_cn: 'v. 加速；促进',
    example_en: 'The car accelerated quickly on the highway.',
    example_cn: '汽车在高速公路上快速加速。',
    difficulty: 3,
    category: 'CET6',
  },
  {
    word: 'accomplish',
    phonetic: '/əˈkɑːmplɪʃ/',
    meaning_cn: 'v. 完成；实现',
    example_en: 'She accomplished her goal of running a marathon.',
    example_cn: '她完成了跑马拉松的目标。',
    difficulty: 2,
    category: 'CET4',
  },
  {
    word: 'accurate',
    phonetic: '/ˈækjərət/',
    meaning_cn: 'adj. 精确的；准确的',
    example_en: 'The report provides an accurate description of the situation.',
    example_cn: '报告提供了对情况的准确描述。',
    difficulty: 2,
    category: 'CET4',
  },
  {
    word: 'acknowledge',
    phonetic: '/əkˈnɑːlɪdʒ/',
    meaning_cn: 'v. 承认；致谢',
    example_en: 'He acknowledged his mistake and apologized.',
    example_cn: '他承认了错误并道歉。',
    difficulty: 3,
    category: 'CET6',
  },
  {
    word: 'acquire',
    phonetic: '/əˈkwaɪər/',
    meaning_cn: 'v. 获得；学到',
    example_en: 'She acquired a new skill through practice.',
    example_cn: '她通过练习获得了新技能。',
    difficulty: 3,
    category: 'CET6',
  },
  {
    word: 'adapt',
    phonetic: '/əˈdæpt/',
    meaning_cn: 'v. 适应；改编',
    example_en: 'You need to adapt to the new environment.',
    example_cn: '你需要适应新环境。',
    difficulty: 2,
    category: 'CET4',
  },
];

const initDb = async () => {
  try {
    console.log('正在初始化数据库...');

    // 同步表结构（使用 alter 避免外键冲突）
    await sequelize.query('SET FOREIGN_KEY_CHECKS = 0');
    await sequelize.sync({ alter: true });
    await sequelize.query('SET FOREIGN_KEY_CHECKS = 1');
    console.log('✓ 表结构同步成功');

    // 检查是否已有单词数据
    const existingCount = await Word.count();
    if (existingCount === 0) {
      // 插入示例单词
      await Word.bulkCreate(sampleWords);
      console.log(`✓ 成功插入 ${sampleWords.length} 个示例单词`);
    } else {
      console.log(`✓ 数据库已有 ${existingCount} 个单词，跳过插入`);
    }
    console.log(`✓ 成功插入 ${sampleWords.length} 个示例单词`);

    console.log('数据库初始化完成！');
    process.exit(0);
  } catch (error) {
    console.error('数据库初始化失败:', error);
    process.exit(1);
  }
};

initDb();

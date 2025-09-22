class QSO {
  constructor (fields) {
    Object.assign(this, fields);
  }
}

function parseADIF (adiContent) {
  const qsos = [];

  // 分割头部和记录部分
  // 支持 <EOH> 或 <eoh>（不区分大小写）
  const eohMatch = adiContent.match(/<eoh>/i);
  const eohIndex = eohMatch ? eohMatch.index : -1;
  if (eohIndex === -1) throw new Error('Invalid ADIF file: Missing <EOH> tag');
  const recordsContent = adiContent.slice(eohIndex + 5); // 5是<EOH>的长度

  // 分割记录块并过滤空内容
  const recordBlocks = recordsContent.split(/<eor>\s*/i).filter(block => block.trim());

  recordBlocks.forEach(block => {
    const fields = parseRecord(block);
    qsos.push(new QSO(fields));
  });

  return qsos;
}

function parseRecord (recordBlock) {
  const fields = {};
  const regex = /<([A-Z_]+):(\d+)>\s*([^<]*)/gi;

  // 清理换行和多余空格
  const cleanedBlock = recordBlock
    .replace(/\r\n/g, ' ')
    .replace(/\n/g, ' ')
    .replace(/\s+/g, ' ');

  let match;
  while ((match = regex.exec(cleanedBlock)) !== null) {
    const fieldName = match[1].toUpperCase();
    const length = parseInt(match[2], 10);
    let value = match[3].trim();

    // 根据ADIF规范截取指定长度
    if (value.length > length) {
      value = value.substring(0, length);
    }
    fields[fieldName] = value.trim();
  }

  return fields;
}

export default { QSO, parseADIF };
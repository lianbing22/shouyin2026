const fs = require('fs')
const path = require('path')

const file = path.resolve(__dirname, '../node_modules/@dcloudio/vue-cli-plugin-uni/packages/vue-loader/lib/loaders/templateLoader.js')

if (!fs.existsSync(file)) {
  process.exit(0)
}

const source = fs.readFileSync(file, 'utf8')
const from = "return code + `\\nexport { render, staticRenderFns, recyclableRender, components }`"
const to = "return code + `\\nvar recyclableRender = typeof recyclableRender === 'undefined' ? null : recyclableRender\\nvar components = typeof components === 'undefined' ? null : components\\nexport { render, staticRenderFns, recyclableRender, components }`"

if (source.includes(to)) {
  process.exit(0)
}

if (!source.includes(from)) {
  console.warn('[patch-uni-template-loader] target line not found')
  process.exit(0)
}

fs.writeFileSync(file, source.replace(from, to))
console.log('[patch-uni-template-loader] patched templateLoader.js')

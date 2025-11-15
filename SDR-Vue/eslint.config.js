import js from '@eslint/js'
import vuePlugin from 'eslint-plugin-vue'
import tsParser from '@typescript-eslint/parser'
import tsPlugin from '@typescript-eslint/eslint-plugin'

export default [
  js.configs.recommended,
  {
    files: ['**/*.ts', '**/*.vue'],
    languageOptions: { parser: tsParser, ecmaVersion: 'latest', sourceType: 'module' },
    plugins: { vue: vuePlugin, '@typescript-eslint': tsPlugin },
    rules: {
      'no-console': 'error',
      'vue/no-mutating-props': 'warn'
    }
  }
]
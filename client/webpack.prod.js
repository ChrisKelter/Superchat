const webpack = require('webpack')
const merge = require('webpack-merge')
var OptimizeCssAssetsPlugin = require('optimize-css-assets-webpack-plugin')
var UglifyJsPlugin = require('uglifyjs-webpack-plugin')
const common = require('./webpack.common')

const optimization = {
  optimization: {
    minimizer: [
      new UglifyJsPlugin({
        uglifyOptions: {
          mangle: {
            keep_fnames: true,
          },
        },
      })
    ],
  },
  plugins: [
    new OptimizeCssAssetsPlugin(),
  ],
}

module.exports = merge.smart(common, optimization, {
  mode: 'production'
})
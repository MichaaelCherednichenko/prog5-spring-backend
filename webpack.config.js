import fs from 'fs'
import MiniCssExtractPlugin from 'mini-css-extract-plugin'
import path from 'path'

const jsDirectory = path.resolve('src/main/js')
const entries = Object.fromEntries(
    fs.readdirSync(jsDirectory)
        .filter(file => file.endsWith('.js'))
        .map(file => [ path.basename(file, '.js'), path.join(jsDirectory, file) ])
)

const config = {
    entry: entries,
    devtool: 'source-map',
    mode: 'development',
    plugins: [
        new MiniCssExtractPlugin({
            filename: 'css/bundle-[name].css'
        })
    ],
    module: {
        rules: [
            {
                test: /\.s?css$/i,
                use: [ MiniCssExtractPlugin.loader, 'css-loader', 'sass-loader' ]
            },
            {
                test: /\.(png|svg|jpe?g|gif)$/i,
                type: 'asset/resource',
                generator: { filename: 'images/[name]-[hash][ext]' }
            },
            {
                test: /\.(woff2?|eot|ttf|otf)$/i,
                type: 'asset/resource',
                generator: { filename: 'fonts/[name]-[hash][ext]' }
            }
        ]
    },
    output: {
        path: path.resolve('src/main/resources/static'),
        filename: 'js/bundle-[name].js',
        clean: {
            keep: /images\//
        }
    }
}

export default config

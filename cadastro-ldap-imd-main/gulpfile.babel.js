/* Requerimento dos módulos instalados */
import { task, src, dest, parallel, series, watch } from 'gulp'
import { init, write } from 'gulp-sourcemaps'
import babel from 'gulp-babel'
import rename from 'gulp-rename'
import uglify from 'gulp-uglify'
import plumber from 'gulp-plumber'
import gulpSass from 'gulp-sass'
import dartSass from 'sass'

const sass = gulpSass(dartSass)

const staticDir = 'src/main/resources/static';
const path = {
  styles: {
    src: `${staticDir}/dev/scss`,
    dist: `${staticDir}/css`
  },
  scripts: {
    src: `${staticDir}/dev/js`,
    dist: `${staticDir}/js`
  },
  images: {
    src: `${staticDir}/dev/img`,
    dist: `${staticDir}/img`
  }
}

/* SASS Styles */
// Layout Externo
const layoutExterno = (cb) => {
  const input = `${path.styles.src}/decorators/layout-externo.scss`
  const output = `${path.styles.dist}/`

  src(input)
    .pipe(plumber())
    .pipe(init())
    .pipe(sass({ outputStyle: 'compressed' }).on('error', sass.logError))
    .pipe(rename({
      suffix: '.min',
      extname: '.css'
    }))
    .pipe(write('.'))
    .pipe(plumber.stop())
    .pipe(dest(output))

  cb()
}

task('layoutExternoAssets', parallel([layoutExterno]))

// Layout Externo Invertido
const layoutExternoInvertido = (cb) => {
  const input = `${path.styles.src}/decorators/layout-externo-invertido.scss`
  const output = `${path.styles.dist}/`

  src(input)
    .pipe(plumber())
    .pipe(init())
    .pipe(sass({ outputStyle: 'compressed' }).on('error', sass.logError))
    .pipe(rename({
      suffix: '.min',
      extname: '.css'
    }))
    .pipe(write('.'))
    .pipe(plumber.stop())
    .pipe(dest(output))

  cb()
}

task('layoutExternoInvertidoAssets', parallel([layoutExternoInvertido]))

// Layout Interno
const layoutInterno = (cb) => {
  const input = `${path.styles.src}/decorators/layout-interno.scss`
  const output = `${path.styles.dist}/`

  src(input)
    .pipe(plumber())
    .pipe(init())
    .pipe(sass({ outputStyle: 'compressed' }).on('error', sass.logError))
    .pipe(rename({
      suffix: '.min',
      extname: '.css'
    }))
    .pipe(write('.'))
    .pipe(plumber.stop())
    .pipe(dest(output))

  cb()
}

task('layoutInternoAssets', parallel([layoutInterno]))

// Components
const componentRequisitosSenha = (cb) => {
  const input = `${path.styles.src}/components/requisitos-senha.scss`
  const output = `${path.styles.dist}/`

  src(input)
    .pipe(plumber())
    .pipe(init())
    .pipe(sass({ outputStyle: 'compressed' }).on('error', sass.logError))
    .pipe(rename({
      suffix: '.min',
      extname: '.css'
    }))
    .pipe(write('.'))
    .pipe(plumber.stop())
    .pipe(dest(output))

  cb()
}

task('components', parallel([componentRequisitosSenha]))

// Accessibility Script
const accessibilityScript = (cb) => {
  const input = `${path.scripts.src}/accessibility.js`
  const output = `${path.scripts.dist}/`

  src(input, { sourcemaps: true })
    .pipe(plumber())
    .pipe(init())
    .pipe(babel())
    .pipe(uglify())
    .pipe(rename({
      suffix: '.min',
      extname: '.js'
    }))
    .pipe(write('.'))
    .pipe(plumber.stop())
    .pipe(dest(output))

  cb()
}

task('accessibilityScriptAssets', parallel([accessibilityScript]))

/* Observa as mudanças nos arquivos do diretório informado e executa a função */
const watcher = () => {
  // Styles
  watch(
    [path.styles.src + '/*', path.styles.src + '/**/*'],
    parallel(['layoutExternoAssets', 'layoutExternoInvertidoAssets', 'layoutInternoAssets', 'components'])
  )

  // Scripts
  watch(
    [path.scripts.src + '/*', path.scripts.src + '/**/*'],
    parallel(['accessibilityScriptAssets'])
  )
}
watcher.description = 'watching all changes in every files and folders'

/* Tarefa padrão do gulp */
task('default', series(
  ['layoutExternoAssets', 'layoutExternoInvertidoAssets', 'layoutInternoAssets', 'components'],
  ['accessibilityScriptAssets'],
  watcher
))
// Кинескоп: выпуклый экран, строки, цветные точки и мягкое свечение.
precision highp float;

uniform sampler2D uTexSampler;
varying vec2 vPosition;

const float LINE_HEIGHT = 3.0;
const vec2 GLOW = vec2(0.003, 0.0053);

// Плеер отдаёт линейный свет, а цвета подобраны для глаза, то есть после гаммы.
vec3 frame(vec2 position) {
    return sqrt(texture2D(uTexSampler, clamp(position, 0.0, 1.0)).rgb);
}

void main() {
    vec2 screen = vPosition * 2.0 - 1.0;
    screen *= 1.0 + screen.yx * screen.yx * vec2(0.035, 0.05);
    vec2 position = screen * 0.5 + 0.5;

    vec3 glow = (frame(position + GLOW) + frame(position - GLOW) +
        frame(position + vec2(GLOW.x, -GLOW.y)) + frame(position - vec2(GLOW.x, -GLOW.y))) * 0.25;
    vec3 color = frame(position) * 0.85 + glow * 0.4;

    color *= 0.86 + 0.14 * sin(gl_FragCoord.y / LINE_HEIGHT * 6.2832);
    float stripe = mod(floor(gl_FragCoord.x), 3.0);
    color *= stripe < 0.5 ? vec3(1.22, 0.88, 0.88) : stripe < 1.5 ? vec3(0.88, 1.22, 0.88) : vec3(0.88, 0.88, 1.22);

    vec2 border = smoothstep(vec2(0.0), vec2(0.012, 0.02), min(position, 1.0 - position));
    vec2 edge = vPosition - 0.5;
    color *= 1.08 * border.x * border.y * (1.0 - dot(edge, edge) * 0.55);

    color = clamp(color, 0.0, 1.0);
    gl_FragColor = vec4(color * color, 1.0);
}

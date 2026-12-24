// Кинескоп: выпуклый экран, строки, цветные точки и мягкое свечение.
// Если внутри видео есть чёрные поля, на них рисуется корпус телевизора, а слова остаются поверх.
precision highp float;

uniform sampler2D uTexSampler;
uniform float uBarWidth;
varying vec2 vPosition;

const float LINE_HEIGHT = 3.0;
const float ROUNDING = 0.05;
const vec2 GLOW = vec2(0.003, 0.0053);

vec3 frame(vec2 position) {
    return texture2D(uTexSampler, clamp(position, 0.0, 1.0)).rgb;
}

float brightness(vec3 color) {
    return max(color.r, max(color.g, color.b));
}

float circle(vec2 point, vec2 center, float radius) {
    return 1.0 - smoothstep(radius - 0.003, radius, length(point - center));
}

// Координаты в долях высоты кадра, начало в левом нижнем углу.
vec3 televisionBody(vec2 point, float ratio, float bar) {
    vec3 color = mix(vec3(0.36, 0.19, 0.12), vec3(0.42, 0.23, 0.15), step(0.2, fract(point.y * 30.0)));
    float side = point.x < ratio * 0.5 ? point.x : ratio - point.x;
    vec2 fromPanel = abs(vec2(side - bar * 0.47, point.y - 0.64)) - vec2(bar * 0.32, 0.22);
    color = mix(vec3(0.106, 0.129, 0.212), color, smoothstep(0.0, 0.004, max(fromPanel.x, fromPanel.y)));
    if (max(fromPanel.x, fromPanel.y) > -0.02) return color;
    if (point.x < ratio * 0.5) return color * mix(0.45, 1.0, step(0.4, fract(point.y * 38.0)));

    float radius = min(bar * 0.2, 0.07);
    vec2 knob = vec2(side, point.y);
    vec2 upper = vec2(bar * 0.47, 0.72);
    vec2 lower = vec2(bar * 0.47, 0.54);
    color = mix(color, vec3(0.60, 0.57, 0.50), max(circle(knob, upper, radius * 1.12), circle(knob, lower, radius * 1.12)));
    color = mix(color, vec3(0.91, 0.89, 0.82), max(circle(knob, upper, radius), circle(knob, lower, radius)));
    vec2 mark = abs(knob - upper - vec2(0.0, radius * 0.5)) - vec2(0.005, radius * 0.4);
    vec2 turnedMark = abs(knob - lower - vec2(radius * 0.5, 0.0)) - vec2(radius * 0.4, 0.005);
    float isMark = max(step(max(mark.x, mark.y), 0.0), step(max(turnedMark.x, turnedMark.y), 0.0));
    return mix(color, vec3(0.106, 0.129, 0.212), isMark);
}

void main() {
    vec2 position = vPosition;
    float border = 1.0;
    if (uBarWidth == 0.0) {
        vec2 screen = vPosition * 2.0 - 1.0;
        screen *= 1.0 + screen.yx * screen.yx * vec2(0.035, 0.05);
        position = screen * 0.5 + 0.5;
        vec2 borders = smoothstep(vec2(0.0), vec2(0.012, 0.02), min(position, 1.0 - position));
        border = borders.x * borders.y;
    }

    vec3 first = frame(position + GLOW);
    vec3 second = frame(position - GLOW);
    vec3 third = frame(position + vec2(GLOW.x, -GLOW.y));
    vec3 fourth = frame(position - vec2(GLOW.x, -GLOW.y));
    vec3 center = frame(position);
    vec3 color = center * 0.85 + (first + second + third + fourth) * 0.1;

    color *= 0.86 + 0.14 * sin(gl_FragCoord.y / LINE_HEIGHT * 6.2832);
    float stripe = mod(floor(gl_FragCoord.x), 3.0);
    color *= stripe < 0.5 ? vec3(1.22, 0.88, 0.88) : stripe < 1.5 ? vec3(0.88, 1.22, 0.88) : vec3(0.88, 0.88, 1.22);

    vec2 edge = vPosition - 0.5;
    color *= 1.08 * border * (1.0 - dot(edge, edge) * 0.55);

    if (uBarWidth > 0.0) {
        float ratio = 1.7778;
        float bar = uBarWidth * ratio;
        vec2 point = vec2(vPosition.x * ratio, vPosition.y);
        // Расстояние до экрана со скруглёнными углами: внутри него меньше нуля.
        vec2 fromScreen = abs(point - vec2(ratio * 0.5, 0.5)) - vec2(ratio * 0.5 - bar, 0.5) + ROUNDING;
        float outside = length(max(fromScreen, 0.0)) - ROUNDING;
        if (outside > -0.002) {
            // Чёрная обводка букв сохраняется там, где рядом есть светлая точка.
            float light = max(brightness(center), max(max(brightness(first), brightness(second)),
                max(brightness(third), brightness(fourth))));
            float isWord = step(point.x, bar) + step(ratio - bar, point.x) > 0.0 ? smoothstep(0.04, 0.2, light) : 0.0;
            vec3 body = televisionBody(point, ratio, bar) * smoothstep(0.022, 0.026, outside);
            color = mix(color, mix(body, color, isWord), smoothstep(-0.002, 0.0, outside));
        }
    }

    gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}

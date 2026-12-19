#version 330

layout(std140) uniform ImGuiProjection {
    vec4 ScaleTranslate;
};

in vec2 Position;
in vec2 UV0;
in vec4 Color;

out vec2 texCoord;
out vec4 vertexColor;

void main() {
    gl_Position = vec4(Position * ScaleTranslate.xy + ScaleTranslate.zw, 0.0, 1.0);
    texCoord = UV0;
    vertexColor = Color;
}

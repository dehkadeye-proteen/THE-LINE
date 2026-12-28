package com.theline.core;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.physics.box2d.*;

public final class TheLineGame extends ApplicationAdapter {
    private static final float WORLD_W = 16f;
    private static final float WORLD_H = 9f;
    private static final float BUTTON_Y = 7.65f;
    private static final float GAP_LEFT = 5.8f;
    private static final float GAP_RIGHT = 10.2f;
    private static final float MOVE_SPEED = 3.2f;
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private Viewport viewport;
    private World world;
    private Body ground;
    private Body boy;
    private final Array<Body> drawnBodies = new Array<>();
    private final Array<Vector2> stroke = new Array<>();
    private final Array<Vector2> committedLines = new Array<>();
    private boolean drawing;
    private int moveDirection;
    private boolean reunion;
    private float reunionTime;
    private float sceneTime;

    @Override public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(WORLD_W, WORLD_H, camera);
        viewport.apply(true);
        camera.position.set(WORLD_W / 2f, WORLD_H / 2f, 0);
        camera.update();

        Box2D.init();
        world = new World(new Vector2(0, -9.8f), true);
        createGround();
        boy = createBoy();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (button == Input.Buttons.RIGHT || reunion) return false;
                Vector2 p = worldPoint(sx, sy);
                if (inside(p, 0.45f, BUTTON_Y, 1.75f, 8.45f)) {
                    moveDirection = -1;
                    return true;
                }
                if (inside(p, 1.95f, BUTTON_Y, 3.25f, 8.45f)) {
                    moveDirection = 1;
                    return true;
                }
                if (inside(p, 12.35f, BUTTON_Y, 13.95f, 8.45f)) {
                    resetScene();
                    return true;
                }
                if (inside(p, 14.15f, BUTTON_Y, 15.75f, 8.45f)) {
                    clearDrawnLines();
                    return true;
                }
                if (p.y < 7.25f) {
                    drawing = true;
                    stroke.clear();
                    stroke.add(p);
                    return true;
                }
                return false;
            }
            @Override public boolean touchDragged(int sx, int sy, int pointer) {
                if (!drawing) return false;
                Vector2 p = worldPoint(sx, sy);
                if (stroke.size == 0 || stroke.peek().dst2(p) > 0.025f) stroke.add(p);
                return true;
            }
            @Override public boolean touchUp(int sx, int sy, int pointer, int button) {
                moveDirection = 0;
                if (!drawing) return true;
                drawing = false;
                Vector2 p = worldPoint(sx, sy);
                if (stroke.size == 0 || stroke.peek().dst2(p) > 0.01f) stroke.add(p);
                commitStroke();
                return true;
            }
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.R) resetScene();
                if (keycode == Input.Keys.C) clearDrawnLines();
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.A) moveDirection = -1;
                if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.D) moveDirection = 1;
                return true;
            }
            @Override public boolean keyUp(int keycode) {
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.RIGHT
                        || keycode == Input.Keys.A || keycode == Input.Keys.D) moveDirection = 0;
                return true;
            }
        });
    }

    private boolean inside(Vector2 p, float x1, float y1, float x2, float y2) {
        return p.x >= x1 && p.x <= x2 && p.y >= y1 && p.y <= y2;
    }

    private Vector2 worldPoint(int sx, int sy) {
        Vector2 p = new Vector2(sx, sy);
        viewport.unproject(p);
        return p;
    }

    private void createGround() {
        BodyDef bd = new BodyDef();
        ground = world.createBody(bd);
        EdgeShape edge = new EdgeShape();
        edge.set(0.3f, 1.0f, GAP_LEFT, 1.0f);
        ground.createFixture(edge, 0);
        edge.set(GAP_RIGHT, 1.0f, 15.7f, 1.0f);
        ground.createFixture(edge, 0);
        edge.dispose();
    }

    private Body createBoy() {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.position.set(2.2f, 2.0f);
        Body body = world.createBody(bd);
        CircleShape circle = new CircleShape();
        circle.setRadius(0.22f);
        FixtureDef fd = new FixtureDef();
        fd.shape = circle;
        fd.density = 1.0f;
        fd.friction = 0.85f;
        body.createFixture(fd);
        circle.dispose();
        body.setFixedRotation(true);
        return body;
    }

    private void commitStroke() {
        if (stroke.size < 2) { stroke.clear(); return; }
        Body lineBody = world.createBody(new BodyDef());
        for (int i = 1; i < stroke.size; i++) {
            Vector2 a = stroke.get(i - 1);
            Vector2 b = stroke.get(i);
            Vector2 delta = new Vector2(b).sub(a);
            float length = delta.len();
            if (length < 0.08f) continue;
            PolygonShape segment = new PolygonShape();
            segment.setAsBox(length * 0.5f, 0.055f,
                new Vector2((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f),
                delta.angleRad());
            FixtureDef fd = new FixtureDef();
            fd.shape = segment;
            fd.friction = 0.9f;
            lineBody.createFixture(fd);
            segment.dispose();
        }
        if (lineBody.getFixtureList().size > 0) drawnBodies.add(lineBody);
        else world.destroyBody(lineBody);
        for (Vector2 point : stroke) committedLines.add(new Vector2(point));
        stroke.clear();
    }

    private void clearDrawnLines() {
        if (reunion) return;
        for (Body body : drawnBodies) world.destroyBody(body);
        drawnBodies.clear();
        committedLines.clear();
    }

    private void resetScene() {
        reunion = false;
        reunionTime = 0;
        moveDirection = 0;
        boy.setLinearVelocity(0, 0);
        boy.setAngularVelocity(0);
        boy.setTransform(2.2f, 2.0f, 0);
    }

    private void updateScene(float delta) {
        sceneTime += delta;
        if (!reunion) {
            float horizontal = moveDirection * MOVE_SPEED;
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) horizontal = -MOVE_SPEED;
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) horizontal = MOVE_SPEED;
            boy.setLinearVelocity(horizontal, boy.getLinearVelocity().y);
            if (boy.getPosition().x >= 11.35f && boy.getPosition().y > 0.55f) {
                reunion = true;
                reunionTime = 0;
                moveDirection = 0;
                boy.setLinearVelocity(0, 0);
            } else if (boy.getPosition().y < -1.5f) {
                resetScene();
            }
        } else {
            reunionTime += delta;
            boy.setLinearVelocity(0, 0);
        }
    }

    @Override public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f);
        updateScene(delta);
        world.step(1f / 60f, 6, 2);
        Gdx.gl.glClearColor(0.985f, 0.98f, 0.955f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        shapes.setProjectionMatrix(camera.combined);

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.12f, 0.12f, 0.12f, 1);
        shapes.rect(0.45f, BUTTON_Y, 1.3f, 0.8f);
        shapes.rect(1.95f, BUTTON_Y, 1.3f, 0.8f);
        shapes.rect(12.35f, BUTTON_Y, 1.6f, 0.8f);
        shapes.rect(14.15f, BUTTON_Y, 1.6f, 0.8f);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.06f, 0.06f, 0.06f, 1);
        shapes.line(0.3f, 1f, GAP_LEFT, 1f);
        shapes.line(GAP_RIGHT, 1f, 15.7f, 1f);
        for (int i = 1; i < committedLines.size; i++) shapes.line(committedLines.get(i - 1), committedLines.get(i));
        float boyHop = reunion ? Math.max(0, MathUtils.sin(reunionTime * 7f)) * 0.18f : 0;
        drawBoy(boy.getPosition().x, boy.getPosition().y + boyHop);
        drawDog(12.25f, 1.38f, reunion ? MathUtils.sin(reunionTime * 15f) : MathUtils.sin(sceneTime * 2f) * 0.12f);
        for (int i = 1; i < stroke.size; i++) shapes.line(stroke.get(i - 1), stroke.get(i));
        if (reunion) {
            drawFriendshipMarks(11.8f, 2.35f, reunionTime);
        }
        shapes.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, "<", 0.95f, 8.18f);
        font.draw(batch, ">", 2.45f, 8.18f);
        font.draw(batch, "RESET", 12.62f, 8.15f);
        font.draw(batch, "CLEAR", 14.43f, 8.15f);
        font.setColor(0.18f, 0.18f, 0.18f, 1f);
        if (reunion) {
            font.draw(batch, "A new friend!", 5.25f, 8.15f);
        } else {
            font.draw(batch, "Draw a bridge, then use arrows to walk", 4.0f, 8.15f);
        }
        batch.end();
    }

    private void drawBoy(float x, float y) {
        shapes.line(x, y + 0.12f, x - 0.02f, y - 0.28f);
        shapes.line(x - 0.02f, y - 0.05f, x - 0.27f, y - 0.20f);
        shapes.line(x - 0.02f, y - 0.05f, x + 0.23f, y - 0.18f);
        shapes.line(x - 0.02f, y - 0.28f, x - 0.19f, y - 0.52f);
        shapes.line(x - 0.02f, y - 0.28f, x + 0.19f, y - 0.49f);
        shapes.circle(x, y + 0.30f, 0.18f, 20);
        shapes.circle(x - 0.13f, y + 0.34f, 0.10f, 16);
        shapes.circle(x - 0.04f, y + 0.46f, 0.11f, 16);
        shapes.circle(x + 0.08f, y + 0.43f, 0.11f, 16);
        shapes.circle(x + 0.16f, y + 0.32f, 0.09f, 16);
    }

    private void drawDog(float x, float y, float wag) {
        shapes.circle(x, y + 0.22f, 0.30f, 24);
        shapes.circle(x + 0.31f, y + 0.42f, 0.19f, 20);
        shapes.line(x + 0.22f, y + 0.56f, x + 0.12f, y + 0.76f);
        shapes.line(x + 0.12f, y + 0.76f, x + 0.34f, y + 0.62f);
        shapes.line(x + 0.40f, y + 0.58f, x + 0.51f, y + 0.72f);
        shapes.line(x + 0.51f, y + 0.72f, x + 0.54f, y + 0.50f);
        shapes.line(x - 0.16f, y + 0.02f, x - 0.20f, y - 0.22f);
        shapes.line(x + 0.12f, y + 0.02f, x + 0.10f, y - 0.22f);
        shapes.line(x - 0.18f, y + 0.32f, x - 0.43f, y + 0.48f);
        shapes.line(x - 0.43f, y + 0.48f, x - 0.52f, y + 0.38f);
        shapes.line(x - 0.22f, y + 0.28f, x - 0.48f, y + 0.30f + wag * 0.35f);
    }

    private void drawFriendshipMarks(float x, float y, float time) {
        float pulse = 0.08f + Math.max(0, MathUtils.sin(time * 5f)) * 0.08f;
        shapes.circle(x, y + pulse, 0.07f, 12);
        shapes.circle(x + 0.35f, y + 0.25f + pulse, 0.06f, 12);
        shapes.circle(x - 0.28f, y + 0.32f + pulse, 0.05f, 12);
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void dispose() {
        if (world != null) world.dispose();
        if (shapes != null) shapes.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}

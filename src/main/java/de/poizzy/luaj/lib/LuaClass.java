package de.poizzy.luaj.lib;

import de.poizzy.luaj.LuaInstance;
import de.poizzy.luaj.LuaValue;
import de.poizzy.luaj.Varargs;

/**
 * A {@link LuaModule} exposed to Lua as an instantiable class, registered under
 * {@link #name()} as a table with a {@code new} function:
 * <pre>{@code
 * local obj = MyClass.new(1, 2)
 * }</pre>
 *
 * <p>Each call to {@code new} goes through the following steps:
 * <ol>
 *   <li>A fresh Java object is obtained from {@link #createInstance()}.</li>
 *   <li>Its {@link de.poizzy.luaj.annotations.LuaFunction} methods and
 *       {@link de.poizzy.luaj.annotations.LuaField} fields are bound to a new Lua
 *       instance.</li>
 *   <li>The matching {@code constructor} overload is called with the arguments that
 *       were passed to {@code new}.</li>
 * </ol>
 *
 * <p>The object passed to {@code addModule} is only used to determine the class and
 * name. It is a template and never becomes a Lua instance itself.
 *
 * <p>Implementations override whichever {@code constructor} overload fits the arguments
 * they expect. All overloads are no-ops by default, so a class that needs no
 * initialisation does not have to override any of them.
 *
 * @see LuaModule
 * @see de.poizzy.luaj.annotations.LuaFunction
 * @see de.poizzy.luaj.annotations.LuaField
 */
public interface LuaClass extends LuaModule {

    /**
     * Lua-side constructor for {@code new} calls without arguments, called after the
     * instance is fully set up (functions and fields are already bound).
     *
     * <p>Does nothing by default.
     */
    default void constructor() {}

    /**
     * Lua-side constructor for {@code new} calls with one argument, called after the
     * instance is fully set up (functions and fields are already bound).
     *
     * <p>Does nothing by default.
     *
     * @param v1 the first argument passed to {@code new} from Lua
     */
    default void constructor(LuaValue v1) {}

    /**
     * Lua-side constructor for {@code new} calls with two arguments, called after the
     * instance is fully set up (functions and fields are already bound).
     *
     * <p>Does nothing by default.
     *
     * @param v1 the first argument passed to {@code new} from Lua
     * @param v2 the second argument passed to {@code new} from Lua
     */
    default void constructor(LuaValue v1, LuaValue v2) {}

    /**
     * Lua-side constructor for {@code new} calls with three arguments, called after the
     * instance is fully set up (functions and fields are already bound).
     *
     * <p>Does nothing by default.
     *
     * @param v1 the first argument passed to {@code new} from Lua
     * @param v2 the second argument passed to {@code new} from Lua
     * @param v3 the third argument passed to {@code new} from Lua
     */
    default void constructor(LuaValue v1, LuaValue v2, LuaValue v3) {}

    /**
     * Lua-side constructor taking all arguments as a {@link Varargs}. Use this overload
     * for {@code new} calls with more than three arguments or a variable number of
     * arguments.
     *
     * <p>Does nothing by default.
     *
     * @param args all arguments passed to {@code new} from Lua
     */
    default void constructor(Varargs args) {}

    /**
     * Creates a fresh, not yet initialised instance of this class.
     *
     * <p>Called once for every Lua {@code new} call and for every
     * {@code newInstance(...)} call from Java. Implementations must return a new object
     * each time (typically {@code return new MyClass();}), never {@code this} or a
     * shared instance. Function and field binding and the call to a
     * {@code constructor} overload are done by the library afterwards, so this method
     * should do nothing beyond creating the object.
     *
     * @return a new instance of this class
     */
    LuaClass createInstance();

    /**
     * Internal entry point for creating and initialising an instance. Not intended to be
     * called directly; use one of the {@code newInstance(...)} overloads instead.
     *
     * @param template the object whose class defines the new instance
     * @param args     the constructor arguments
     * @return the Lua instance of the newly created object
     */
    static LuaInstance newInstanceInternal(LuaClass template, Varargs args) {
        return LibraryBuilder.instantiate(template, args);
    }

    /**
     * Creates a new instance from Java without constructor arguments. Equivalent to
     * calling {@code new()} from Lua.
     *
     * @return the Lua instance of the newly created object
     */
    default LuaInstance newInstance() {
        return newInstanceInternal(this, LuaValue.NONE);
    }

    /**
     * Creates a new instance from Java with one constructor argument. Equivalent to
     * calling {@code new(v1)} from Lua.
     *
     * @param v1 the first constructor argument
     * @return the Lua instance of the newly created object
     */
    default LuaInstance newInstance(LuaValue v1) {
        return newInstanceInternal(this, v1);
    }

    /**
     * Creates a new instance from Java with two constructor arguments. Equivalent to
     * calling {@code new(v1, v2)} from Lua.
     *
     * @param v1 the first constructor argument
     * @param v2 the second constructor argument
     * @return the Lua instance of the newly created object
     */
    default LuaInstance newInstance(LuaValue v1, LuaValue v2) {
        return newInstanceInternal(this, LuaValue.varargsOf(v1, v2));
    }

    /**
     * Creates a new instance from Java with three constructor arguments. Equivalent to
     * calling {@code new(v1, v2, v3)} from Lua.
     *
     * @param v1 the first constructor argument
     * @param v2 the second constructor argument
     * @param v3 the third constructor argument
     * @return the Lua instance of the newly created object
     */
    default LuaInstance newInstance(LuaValue v1, LuaValue v2, LuaValue v3) {
        return newInstanceInternal(this, LuaValue.varargsOf(v1, v2, v3));
    }

    /**
     * Creates a new instance from Java with an arbitrary number of constructor
     * arguments. Equivalent to calling {@code new(...)} from Lua with the same
     * arguments.
     *
     * @param args the constructor arguments
     * @return the Lua instance of the newly created object
     */
    default LuaInstance newInstance(Varargs args) {
        return newInstanceInternal(this, args);
    }
}
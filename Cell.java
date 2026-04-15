package Model.gamefield;

import Model.effects.Effect;
import Model.units.Mine;
import Model.units.SimpleTile;
import Model.units.Tile;
import Model.units.Unit;

import java.util.*;

// Ячейка поля
public class Cell {

    private Effect _effect;

    public void setEffect(Effect effect) {
        _effect = effect;
    }

    public Effect getEffect() {
        return _effect;
    }
    private List<CellListener> _listeners = new ArrayList<>();
    // ----------------------- Позиция --------------------------

    private final CellPosition _pos;

    public CellPosition getPosition() {
        return _pos;
    }


    // ----------------------- Порождение --------------------------

    private GameField _field_owner;

    public GameField getOwner() {
        return _field_owner;
    }

    public Cell(GameField owner, CellPosition position) {
        _field_owner = owner;
        _pos = position;
    }

    // ---------------------- Соседи -----------------------
    private final Map<Direction, Cell> _neighbors = new HashMap<>();
    
    public Cell getNeighbor(Direction direct) {

        if(_neighbors.containsKey(direct)) {
            return _neighbors.get(direct);
        }        
        
        return null;
    }

    public Map<Direction, Cell> getNeighbors() {
        return Collections.unmodifiableMap(_neighbors);
    }

    // public для тестов, был пакетный
    public void setNeighbor(Direction direct, Cell neighbor) {
        if (neighbor == null) return;
        if(neighbor != this && !isNeighbor(neighbor)) {
            _neighbors.put(direct, neighbor);
            neighbor.setNeighbor(direct.opposite(), this);
        }
    }
    
    public boolean isNeighbor(Cell other) {
        return _neighbors.containsValue(other);
    }

    // ------------------------------- Владение юнитом ---------------------------------

    private List<Unit> _units = new ArrayList<>();

    public List<Unit> getUnits() {
        return new ArrayList<>(_units);
    }

    public Tile getTile(){
        List<Unit> units = getUnits();
        Iterator<Unit> i = units.iterator();

        while (i.hasNext()) {
            Unit unit = i.next();
            if (unit instanceof Tile) {
                return (Tile) unit;
            }
        }
        return null;
    }

    public List<Mine> getMines(){
        List<Unit> units = getUnits();
        Iterator<Unit> i = units.iterator();
        List<Mine> mines = new ArrayList<>();

        while (i.hasNext()) {
            Unit unit = i.next();
            if (unit instanceof Mine) {
                mines.add((Mine) unit);
            }
        }

        return mines;
    }

    public boolean isEmpty() {
        return _units.isEmpty();
    }

    public boolean putUnit(Unit unit) {
        if (unit == null) return false;

        if (unit instanceof Tile && getTile() != null) return false;

        fireUnitPlacced(getUnits());
        return _units.add(unit);
    }
    
    public boolean extractUnit(Unit unit) {
        if (unit == null) return false;

        fireUnitExtracted(getUnits());
        return _units.remove(unit);
    }

    public void addCellListener(CellListener el) { _listeners.add(el); }

    public void removeCellListener(CellListener el) { _listeners.remove(el); }

    private void fireUnitExtracted(List<Unit> units) {
        CellEvent e = new CellEvent(this);
        e.setUnits(units);
        for (CellListener listener : _listeners) {
            listener.unitExtracted(e);
        }
    }

    private void fireUnitPlacced(List<Unit> units) {
        CellEvent e = new CellEvent(this);
        e.setUnits(units);
        for (CellListener listener : _listeners) {
            listener.unitPlaced(e);
        }
    }

    // 1 комит в В
    public String toString() {
        return "[]";
    }

    // 2 комит в В
    public Cell getCell() {
        return this;
    }

    //3 комит в B
    public boolean equals(Cell cell) {
        return cell == this;
    }

    //4 комит в B
    public String sayHello() {
        return "Hi";
    }
}

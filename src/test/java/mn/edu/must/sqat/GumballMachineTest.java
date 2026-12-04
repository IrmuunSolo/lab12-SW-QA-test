package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void constructorWithPositiveStockStartsInIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void constructorWithZeroStockStartsInSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void idleAcceptsCoinAndMovesToReady() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void idleRejectsEjectAndStaysIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleRejectsCrankAndStaysIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleRefillAddsStockAndStaysIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 5, 0);
    }

    @Test
    void readyRejectsExtraCoinAndStaysReady() {
        GumballMachine machine = readyMachine(3);

        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void readyEjectsCoinAndMovesToIdle() {
        GumballMachine machine = readyMachine(3);

        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void readyCrankWithMoreThanOneGumballMovesToIdle() {
        GumballMachine machine = readyMachine(2);

        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 1, 1);
    }

    @Test
    void readyCrankWithOneGumballMovesToSoldOut() {
        GumballMachine machine = readyMachine(1);

        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test
    void dispensingLastGumballConsumesCoin() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.insertCoin());
        assertTrue(machine.hasCoin());

        assertTrue(machine.turnCrank());

        assertMachine(machine, SOLD_OUT, 0, 1);
        assertFalse(machine.hasCoin(), "Сүүлийн бохь гарахад зоос зарцуулагдах ёстой");
    }

    @Test
    void readyRefillAddsStockAndStaysReady() {
        GumballMachine machine = readyMachine(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 5, 0);
    }

    @Test
    void soldOutRejectsCoinAndStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRejectsEjectAndStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRejectsCrankAndStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefillRestoresStockAndMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test
    void nonPositiveRefillIsRejectedInEveryState() {
        GumballMachine idleMachine = new GumballMachine(3);
        GumballMachine readyMachine = readyMachine(3);
        GumballMachine soldOutMachine = new GumballMachine(0);

        for (int amount : new int[]{0, -1}) {
            assertFalse(idleMachine.refill(amount));
            assertMachine(idleMachine, IDLE, 3, 0);

            assertFalse(readyMachine.refill(amount));
            assertMachine(readyMachine, READY, 3, 0);

            assertFalse(soldOutMachine.refill(amount));
            assertMachine(soldOutMachine, SOLD_OUT, 0, 0);
        }
    }

    private static GumballMachine readyMachine(int stock) {
        GumballMachine machine = new GumballMachine(stock);
        assertTrue(machine.insertCoin());
        assertEquals(READY, machine.getState());
        return machine;
    }

    private static void assertMachine(
            GumballMachine machine, GumballMachine.State state,
            int stock, int dispensed) {
        assertAll(
                () -> assertEquals(state, machine.getState(), "Төлөв"),
                () -> assertEquals(stock, machine.getGumballs(), "Үлдэгдэл"),
                () -> assertEquals(dispensed, machine.getDispensed(), "Гаргасан бохь")
        );
    }
}
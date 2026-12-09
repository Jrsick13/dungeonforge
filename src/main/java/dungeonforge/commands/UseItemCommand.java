package dungeonforge.commands;

import dungeonforge.events.GameEvent;
import dungeonforge.items.Hourglass;
import dungeonforge.items.Item;
import dungeonforge.items.Potion;

public class UseItemCommand extends AbstractCommand {

    public UseItemCommand(GameContext ctx, String args) {
        super(ctx, args);
    }

    @Override
    protected boolean doExecute() {
        Item item = player().findItem(args);
        if (item == null) {
            bus().message("You have nothing like that to use.");
            return false;
        }

        if (item instanceof Potion potion) {
            player().heal(potion.getHealAmount());
            player().removeItem(item);
            bus().publish(GameEvent.message("You drink " + potion.getName() + ". HP " + player().getHp() +
                    " / " + player().getMaxHp()));
            return true;
        }

        if (item instanceof Hourglass hourglass) {
            if (!hourglass.hasCharges()) {
                bus().message("The " + hourglass.getName() + " is out of charges.");
                return false;
            }
            if (!ctx.getHistory().undoLast()) {
                bus().message("Nothing happens—there is nothing in history to rewind.");
                return false;
            }
            hourglass.spendCharge();
            bus().publish(GameEvent.message("You turn the " + hourglass.getName() +
                    ", rewinding time! (" + hourglass.getCharges() + " charges left)"));
            return false;
        }

        bus().message("You cannot think of a use for " + item.getName() + " right now.");
        return false;
    }

    @Override
    public String getDescription() { return ("use " + args).trim(); }
}
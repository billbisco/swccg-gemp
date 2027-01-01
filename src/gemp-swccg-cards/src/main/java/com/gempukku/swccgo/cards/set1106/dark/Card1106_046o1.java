package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: The Emperor (V)
 * Text state: o1 (Original Virtual Set 6 revised slip (12 January 2004; 12 October 2004 with the verbs reversed); docs/legacy-versions.md "Text states")
 * <p>
 * As the first slip, but "never": the site restriction holds even if his game text is canceled.
 */
public class Card1106_046o1 extends Card1106_046o {
    public Card1106_046o1() {
        super();
        setGameText("Never deploys or moves to a site opponent occupies (except the Senate). Once per turn, may lose 1 Force to target a character present at same site (free if in a battle): character is defense value -4 until end of turn. OR Draw destiny. If destiny +1 > defense value, character lost. At opponent's Senate, politics = 4 and game text may not be canceled.");
        setTextState(new TextState("1106_46", "PC-E1",
                "Original Virtual Set 6 revised slip (12 January 2004; 12 October 2004 with the verbs reversed)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileInPlayEvenIfGameTextCanceledModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotMoveToLocationModifier(self, siteHeMayNotEnter(game, self)));
        return modifiers;
    }
}

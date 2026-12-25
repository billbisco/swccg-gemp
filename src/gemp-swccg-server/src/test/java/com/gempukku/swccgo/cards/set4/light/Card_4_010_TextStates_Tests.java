package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Han's Toolkit (4_10; Players Committee errata of 2017 to 2024: "except those immune to Alter or Control") and Decipher's 2002
 * errata 4_10d and printed text 4_10o, which have no such exception (docs/legacy-versions.md "Text states").
 */
public class Card_4_010_TextStates_Tests extends TextStateTestBase {
    @Test
    public void HansToolkitTextsAreCorrect() {
        var scn = space(Map.of("d", "4_10d", "o", "4_10o", "bare", "4_10"), Map.of());
        assertTextState(scn.GetLSCard("d"), "4_10", "D-E1",
                "Use 1 Force to deploy on one of your characters, vehicles or starships (free on Falcon or Han). While aboard a vehicle or starship, you may use 1 Force to cancel any Interrupt or Effect of any kind which targets that vehicle or starship.",
                LocalDate.of(2002, 1, 29), LocalDate.of(2017, 5, 31));
        assertEquals("Use 1 Force to deploy on one of your characters, vehicles or starships (free on Falcon or Han). While aboard a vehicle or starship, you may use 1 Force to cancel any Interrupt or Effect of any kind (except those immune to Alter or Control) which targets that vehicle or starship.",
                scn.GetLSCard("bare").getBlueprint().getGameText());
    }

    /** Lateral Damage (Utinni Effect) or Ion Cannon-like Effect on the X-wing, immune to a title or not; may the Toolkit cancel it? */
    private static boolean mayCancel(String id, String immuneTo) {
        var scn = space(Map.of("toolkit", id, "xwing", "1_146"), Map.of("damage", "1_222", "system", "1_289"));
        var xwing = scn.GetLSCard("xwing");
        var damage = scn.GetDSCard("damage");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), xwing);
        scn.AttachCardsTo(xwing, scn.GetLSCard("toolkit"));
        scn.AttachCardsTo(scn.GetDSCard("system"), damage);
        damage.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, xwing, Filters.sameCardId(xwing));
        if (immuneTo != null) {
            scn.ApplyAdHocModifier(new ImmuneToTitleModifier(damage, damage, immuneTo));
        }
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        boolean may = lightMay(scn, scn.GetLSCard("toolkit"), "Cancel");
        if (may) {
            scn.LSUseCardAction(scn.GetLSCard("toolkit"));
            if (scn.LSHasCardChoiceAvailable(damage)) {
                scn.LSChooseCard(damage);
            }
            scn.PassAllResponses();
            assertTrue(lost(damage));
        }
        return may;
    }

    @Test
    public void HansToolkitDoesNotCancelAnEffectImmuneToAlterOrControl() {
        assertTrue(mayCancel("4_10", null));
        assertFalse(mayCancel("4_10", Title.Alter));
        assertFalse(mayCancel("4_10", Title.Control));
    }

    @Test
    public void HansToolkitDecipherErrataCancelsAnEffectImmuneToAlterOrControl() {
        assertTrue(mayCancel("4_10d", null));
        assertTrue(mayCancel("4_10d", Title.Alter));
        assertTrue(mayCancel("4_10d", Title.Control));
    }
}

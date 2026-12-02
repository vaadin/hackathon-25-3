package com.vaadin.bakery.base.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.bakery.Application;
import com.vaadin.bakery.TestLogin;
import com.vaadin.bakery.catalogue.ui.StorefrontView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * The navigation, built from the 25.4 route tree.
 *
 * The groups are what a person sees, so they are what is asserted: each parent
 * and the paths under it, in order.
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
class NavigationTreeBrowserlessTest extends SpringBrowserlessTest {

    private Map<String, List<String>> groups() {
        var nav = find(SideNav.class).single();
        return nav.getItems().stream().collect(Collectors.toMap(
                group -> group.getPath() == null ? group.getLabel() : group.getPath(),
                group -> group.getItems().stream().map(SideNavItem::getPath).toList(),
                (a, b) -> a, java.util.LinkedHashMap::new));
    }

    /** ADOPT-01. The Shop group is the storefront and the two entries that name it as their parent. */
    @Test
    void theShopGroupIsTheStorefrontAndItsChildren() {
        TestLogin.out();
        navigate(StorefrontView.class);

        assertEquals(Map.of("shop", List.of("hours", "about")), groups());
    }

    // The staff groups are not asserted here: on 25.4.0-rc1 the layout a
    // browserless test builds still sees the anonymous user whoever the test
    // signed in as, the 25.3 row in specs/FEEDBACK-25.3.md, so a baker's
    // Operations group is asserted in SmokeIT instead.
}

#link <gtk-3>
#link <gdk-3>
#link <gobject-2.0>
#link <glib-2.0>
#link <fontconfig>

//**********************************************
// System & Signal Bindings
//**********************************************
extern "c" U0 gtk_main_quit();
extern "c" U64 g_signal_connect_data(U8 *instance, U8 *detailed_signal, U0 *c_handler, U8 *data, U8 *destroy_data, I32 connect_flags);
extern "c" U32 g_timeout_add(U32 interval, U0 *function, U8 *data);
extern "c" U8 FcConfigAppFontAddFile(U8 *config, U8 *file);
extern "c" I32 system(U8 *command);

#ifdef _WIN32
#link <winmm>
extern "c" I32 PlaySoundA(U8 *pszSound, U8 *hmod, U32 fdwSound);
#link <ws2_32>
extern "c" I32 WSAStartup(U16 wVersionRequested, U8 *lpWSAData);
extern "c" I32 WSACleanup();
extern "c" I64 socket(I32 af, I32 type, I32 protocol);
extern "c" I32 connect(I64 s, U8 *name, I32 namelen);
extern "c" I32 send(I64 s, U8 *buf, I32 len, I32 flags);
extern "c" I32 recv(I64 s, U8 *buf, I32 len, I32 flags);
extern "c" I32 closesocket(I64 s);
#else
extern "c" I32 socket(I32 af, I32 type, I32 protocol);
extern "c" I32 connect(I32 s, U8 *name, I32 namelen);
extern "c" I32 send(I32 s, U8 *buf, I32 len, I32 flags);
extern "c" I32 recv(I32 s, U8 *buf, I32 len, I32 flags);
extern "c" I32 close(I32 s);
#endif

//**********************************************
// GTK Core & Layout Bindings
//**********************************************
extern "c" U0 gtk_init(I32 *argc, U8 ***argv);
extern "c" U8* gtk_window_new(I32 type);
extern "c" U0 gtk_window_set_title(U8 *window, U8 *title);
extern "c" U0 gtk_window_set_default_size(U8 *window, I32 width, I32 height);
extern "c" U0 gtk_widget_show_all(U8 *widget);
extern "c" U0 gtk_widget_set_opacity(U8 *widget, F64 opacity);
extern "c" U0 gtk_widget_set_size_request(U8 *widget, I32 width, I32 height);
extern "c" U0 gtk_main();

extern "c" U8* gtk_box_new(I32 orientation, I32 spacing);
extern "c" U0 gtk_container_add(U8 *container, U8 *widget);
extern "c" U0 gtk_box_pack_start(U8 *box, U8 *child, I32 expand, I32 fill, I32 padding);
extern "c" U8* gtk_stack_new();
extern "c" U8* gtk_stack_switcher_new();
extern "c" U0 gtk_stack_switcher_set_stack(U8 *switcher, U8 *stack);
extern "c" U0 gtk_stack_set_transition_type(U8 *stack, I32 transition);
extern "c" U0 gtk_stack_set_transition_duration(U8 *stack, U32 duration);
extern "c" U0 gtk_stack_set_visible_child_name(U8 *stack, U8 *name);
extern "c" U0 gtk_stack_add_named(U8 *stack, U8 *child, U8 *name);
extern "c" U0 gtk_stack_add_titled(U8 *stack, U8 *child, U8 *name, U8 *title);
extern "c" U8* gtk_label_new(U8 *str);
extern "c" U0 gtk_label_set_text(U8 *label, U8 *str);
extern "c" U8* gtk_entry_new();
extern "c" U0 gtk_entry_set_placeholder_text(U8 *entry, U8 *text);
extern "c" U8* gtk_entry_get_text(U8 *entry);
extern "c" U0 gtk_entry_set_text(U8 *entry, U8 *text);
extern "c" U0 gtk_entry_set_visibility(U8 *entry, I32 visible);
extern "c" U8* gtk_check_button_new_with_label(U8 *label);
extern "c" I32 gtk_toggle_button_get_active(U8 *toggle_button);
extern "c" U0 gtk_toggle_button_set_active(U8 *toggle_button, I32 is_active);
extern "c" U8* gtk_button_new_with_label(U8 *label);
extern "c" U0 gtk_widget_set_name(U8 *widget, U8 *name);
extern "c" U0 gtk_container_set_border_width(U8 *container, U32 border_width);

extern "c" U8* gtk_scrolled_window_new(U8 *hadj, U8 *vadj);
extern "c" U0 gtk_scrolled_window_set_policy(U8 *scrolled_window, I32 hscrollbar_policy, I32 vscrollbar_policy);
extern "c" U8* gtk_text_view_new();
extern "c" U0 gtk_text_view_set_editable(U8 *text_view, I32 setting);
extern "c" U0 gtk_text_view_set_cursor_visible(U8 *text_view, I32 setting);
extern "c" U0 gtk_text_view_set_wrap_mode(U8 *text_view, I32 wrap_mode);
extern "c" U0 gtk_text_view_set_left_margin(U8 *text_view, I32 margin);
extern "c" U0 gtk_text_view_set_right_margin(U8 *text_view, I32 margin);
extern "c" U0 gtk_text_view_set_top_margin(U8 *text_view, I32 margin);
extern "c" U0 gtk_text_view_set_bottom_margin(U8 *text_view, I32 margin);
extern "c" U8* gtk_text_view_get_buffer(U8 *text_view);
extern "c" U0 gtk_text_buffer_set_text(U8 *buffer, U8 *text, I32 len);

//**********************************************
// GTK CSS Bindings
//**********************************************
extern "c" U8* gtk_css_provider_new();
extern "c" U0 gtk_css_provider_load_from_data(U8 *css_provider, U8 *data, I64 length, U8 *error);
extern "c" U8* gdk_display_get_default();
extern "c" U8* gdk_display_get_default_screen(U8 *display);
extern "c" U0 gtk_style_context_add_provider_for_screen(U8 *screen, U8 *provider, U32 priority);

//**********************************************
// Globals for Animation, Network & Forms
//**********************************************
U8 *g_win = 0;
U8 *g_stack = 0;
U8 *g_switcher = 0;
F64 g_opacity = 0.0;
F64 g_menu_opacity = 0.0;

U8 g_net_buffer[32768];
U8 g_body_buffer[32768];
U8 g_fmt_buffer[32768];
U8 g_req_buffer[8192];
U8 g_access_token[1024];

// Menu / Auth
U8 *g_net_status_label = 0;
U8 *g_login_user = 0;
U8 *g_login_pass = 0;

// Register Heretic & Sins Registry
U8 *g_reg_id = 0;
U8 *g_reg_first = 0;
U8 *g_reg_last = 0;
U8 *g_reg_age = 0;
U8 *g_reg_heresy = 0;
U8 *g_reg_verdict = 0;
U8 *g_reg_baptized = 0;
U8 *g_reg_filter = 0;
U8 *g_reg_status = 0;
U8 *g_reg_list_view = 0;

// Interrogation Tab
U8 *g_int_id = 0;
U8 *g_int_heretic_id = 0;
U8 *g_int_inquisitor_id = 0;
U8 *g_int_room_id = 0;
U8 *g_int_start = 0;
U8 *g_int_methods = 0;
U8 *g_int_outcome = 0;
U8 *g_int_transcript = 0;
U8 *g_int_status = 0;
U8 *g_int_list_view = 0;

// Inventory / Rooms Tab
U8 *g_inv_room_id = 0;
U8 *g_inv_room_num = 0;
U8 *g_inv_level = 0;
U8 *g_inv_cap = 0;
U8 *g_inv_status_in = 0;
U8 *g_inv_status = 0;
U8 *g_inv_list_view = 0;

// Statistics Tab
U8 *g_stat_status = 0;
U8 *g_stat_view = 0;

//**********************************************
// Custom Callbacks & Timers
//**********************************************
U0 QuitHandler() {
    #ifdef _WIN32
    PlaySoundA(0, 0, 0);
    #else
    system("kill -9 $(cat /tmp/inq_music.pid) 2>/dev/null");
    #endif
    gtk_main_quit();
}

I32 FadeInTick(U8 *data) {
    g_opacity = g_opacity + 0.05;
    if (g_opacity >= 1.0) {
        gtk_widget_set_opacity(g_win, 1.0);
        return 0;
    }
    gtk_widget_set_opacity(g_win, g_opacity);
    return 1;
}

I32 FadeInMenuTick(U8 *data) {
    g_menu_opacity = g_menu_opacity + 0.02;
    if (g_menu_opacity >= 1.0) {
        gtk_widget_set_opacity(g_switcher, 1.0);
        return 0;
    }
    gtk_widget_set_opacity(g_switcher, g_menu_opacity);
    return 1;
}

I32 DisableTransition(U8 *data) {
    gtk_stack_set_transition_type(g_stack, 0);
    return 0;
}

I32 SplashToMenu(U8 *data) {
    #ifdef _WIN32
    PlaySoundA("music.wav", 0, 0x20009);
    #else
    system("mpv --loop-file=inf --no-video --af=afade=t=in:ss=0:d=3 music.wav >/dev/null 2>&1 & echo $! > /tmp/inq_music.pid");
    #endif

    gtk_stack_set_visible_child_name(g_stack, "menu");
    g_timeout_add(50, &FadeInMenuTick, 0);
    g_timeout_add(2500, &DisableTransition, 0);
    return 0;
}

//**********************************************
// Minimal String & JSON Helpers (Pure HolyC)
//**********************************************
I32 StrLen(U8 *s) {
    I32 n = 0;
    while (s[n] != 0) n++;
    return n;
}

I32 StrEq(U8 *a, U8 *b) {
    I32 i = 0;
    while (a[i] != 0 && b[i] != 0) {
        if (a[i] != b[i]) return 0;
        i++;
    }
    return a[i] == b[i];
}

I32 BufAppend(U8 *dst, I32 pos, U8 *src) {
    I32 i = 0;
    while (src[i] != 0 && pos < 32700) {
        dst[pos++] = src[i++];
    }
    dst[pos] = 0;
    return pos;
}

I32 BufAppendInt(U8 *dst, I32 pos, I32 val) {
    U8 tmp[16];
    I32 len = 0;
    if (val == 0) {
        dst[pos++] = '0';
        dst[pos] = 0;
        return pos;
    }
    if (val < 0) {
        dst[pos++] = '-';
        val = -val;
    }
    while (val > 0) {
        tmp[len++] = '0' + (val % 10);
        val = val / 10;
    }
    while (len > 0) {
        dst[pos++] = tmp[--len];
    }
    dst[pos] = 0;
    return pos;
}

U8* StrFind(U8 *haystack, U8 *needle) {
    I32 h_len = StrLen(haystack);
    I32 n_len = StrLen(needle);
    I32 i, j;
    for (i = 0; i <= h_len - n_len; i++) {
        I32 match = 1;
        for (j = 0; j < n_len; j++) {
            if (haystack[i + j] != needle[j]) {
                match = 0;
                break;
            }
        }
        if (match) return haystack + i;
    }
    return 0;
}

U8* StrFindRange(U8 *start, U8 *end, U8 *needle) {
    I32 n_len = StrLen(needle);
    U8 *p = start;
    while (p + n_len <= end) {
        I32 match = 1;
        I32 j;
        for (j = 0; j < n_len; j++) {
            if (p[j] != needle[j]) {
                match = 0;
                break;
            }
        }
        if (match) return p;
        p++;
    }
    return 0;
}

I32 JsonGetString(U8 *json, U8 *key_pattern, U8 *out_buf, I32 max_len) {
    U8 *p = StrFind(json, key_pattern);
    if (!p) return 0;
    p = p + StrLen(key_pattern);
    while (*p == ' ' || *p == ':' || *p == '"') p++;
    I32 i = 0;
    while (*p != 0 && *p != '"' && i < max_len - 1) {
        out_buf[i++] = *p++;
    }
    out_buf[i] = 0;
    return i > 0;
}

U0 JsonGetVal(U8 *start, U8 *end, U8 *key_pattern, U8 *out, I32 max_len) {
    U8 *p = StrFindRange(start, end, key_pattern);
    if (!p) {
        out[0] = '-'; out[1] = 0;
        return;
    }
    p = p + StrLen(key_pattern);
    while (p < end && (*p == ' ' || *p == ':')) p++;

    I32 i = 0;
    if (p < end && *p == '"') {
        p++;
        while (p < end && *p != '"' && i < max_len - 1) {
            if (*p == '\\' && (p + 1) < end) p++;
            out[i++] = *p++;
        }
    } else {
        while (p < end && *p != ',' && *p != '}' && *p != ']' && *p != ' ' && i < max_len - 1) {
            out[i++] = *p++;
        }
    }
    out[i] = 0;

    if (i == 0 || StrEq(out, "null")) {
        out[0] = '-'; out[1] = 0;
    }
}

U0 SetEntryFromJson(U8 *entry, U8 *start, U8 *end, U8 *key) {
    U8 val[512];
    JsonGetVal(start, end, key, val, 512);
    if (StrEq(val, "-")) {
        gtk_entry_set_text(entry, "");
    } else {
        gtk_entry_set_text(entry, val);
    }
}

U0 ExtractJsonBody(U8 *resp, U8 *out) {
    U8 *body = StrFind(resp, "\r\n\r\n");
    if (!body) {
        out[0] = 0;
        return;
    }
    body = body + 4;
    while (*body != 0 && *body != '[' && *body != '{') body++;

    I32 len = StrLen(body);
    I32 end = len - 1;
    while (end >= 0 && body[end] != ']' && body[end] != '}') end--;

    I32 i = 0;
    while (i <= end && i < 32700) {
        out[i] = body[i];
        i++;
    }
    out[i] = 0;
}

//**********************************************
// Pretty Formatters for Each Tab
//**********************************************
U0 FormatHeretics(U8 *json, U8 *out) {
    I32 pos = 0;
    I32 count = 0;
    U8 *p = json;
    U8 id[32], first[128], last[128], age[32], bap[16], heresy[128], verdict[128], origin[128], status[64], regdate[64];

    while (*p != 0) {
        while (*p != 0 && *p != '{') p++;
        if (*p == 0) break;
        U8 *obj_start = p;
        while (*p != 0 && *p != '}') p++;
        if (*p == 0) break;
        U8 *obj_end = p;

        JsonGetVal(obj_start, obj_end, "\"id\"", id, 32);
        JsonGetVal(obj_start, obj_end, "\"firstName\"", first, 128);
        JsonGetVal(obj_start, obj_end, "\"lastName\"", last, 128);
        JsonGetVal(obj_start, obj_end, "\"age\"", age, 32);
        JsonGetVal(obj_start, obj_end, "\"baptized\"", bap, 16);
        JsonGetVal(obj_start, obj_end, "\"heresyType\"", heresy, 128);
        JsonGetVal(obj_start, obj_end, "\"verdict\"", verdict, 128);
        JsonGetVal(obj_start, obj_end, "\"originPlace\"", origin, 128);
        JsonGetVal(obj_start, obj_end, "\"status\"", status, 64);
        JsonGetVal(obj_start, obj_end, "\"registrationDate\"", regdate, 64);

        pos = BufAppend(out, pos, "  [#"); pos = BufAppend(out, pos, id);
        pos = BufAppend(out, pos, "]  "); pos = BufAppend(out, pos, first);
        pos = BufAppend(out, pos, " "); pos = BufAppend(out, pos, last);
        pos = BufAppend(out, pos, "  (Wiek: "); pos = BufAppend(out, pos, age);
        pos = BufAppend(out, pos, ")   |   Status: "); pos = BufAppend(out, pos, status);
        pos = BufAppend(out, pos, "\n      Herezja: "); pos = BufAppend(out, pos, heresy);
        pos = BufAppend(out, pos, "   |   Wyrok: "); pos = BufAppend(out, pos, verdict);
        pos = BufAppend(out, pos, "   |   Chrzest: ");
        if (StrEq(bap, "true")) pos = BufAppend(out, pos, "Tak"); else pos = BufAppend(out, pos, "Nie");
        pos = BufAppend(out, pos, "\n      Pochodzenie: "); pos = BufAppend(out, pos, origin);
        pos = BufAppend(out, pos, "   |   Data rejestracji: "); pos = BufAppend(out, pos, regdate);
        pos = BufAppend(out, pos, "\n  ------------------------------------------------------------------------\n");
        count++;
        p++;
    }
    if (count == 0) BufAppend(out, 0, "  Brak zapisanych heretykow dla podanych kryteriow.\n");
}

U0 FormatInterrogations(U8 *json, U8 *out) {
    I32 pos = 0;
    I32 count = 0;
    U8 *p = json;
    U8 id[32], hname[128], iname[128], rnum[64], snum[32], stime[64], methods[256], conf[16], outcome[128], trans[512];

    while (*p != 0) {
        while (*p != 0 && *p != '{') p++;
        if (*p == 0) break;
        U8 *obj_start = p;
        while (*p != 0 && *p != '}') p++;
        if (*p == 0) break;
        U8 *obj_end = p;

        JsonGetVal(obj_start, obj_end, "\"id\"", id, 32);
        JsonGetVal(obj_start, obj_end, "\"hereticName\"", hname, 128);
        JsonGetVal(obj_start, obj_end, "\"inquisitorName\"", iname, 128);
        JsonGetVal(obj_start, obj_end, "\"roomNumber\"", rnum, 64);
        JsonGetVal(obj_start, obj_end, "\"sessionNumber\"", snum, 32);
        JsonGetVal(obj_start, obj_end, "\"startTime\"", stime, 64);
        JsonGetVal(obj_start, obj_end, "\"methods\"", methods, 256);
        JsonGetVal(obj_start, obj_end, "\"confessionObtained\"", conf, 16);
        JsonGetVal(obj_start, obj_end, "\"outcome\"", outcome, 128);
        JsonGetVal(obj_start, obj_end, "\"latestTranscript\"", trans, 512);

        pos = BufAppend(out, pos, "  [Przesluchanie #"); pos = BufAppend(out, pos, id);
        pos = BufAppend(out, pos, " | Sesja "); pos = BufAppend(out, pos, snum);
        pos = BufAppend(out, pos, "]  "); pos = BufAppend(out, pos, hname);
        pos = BufAppend(out, pos, "\n      Inkwizytor: "); pos = BufAppend(out, pos, iname);
        pos = BufAppend(out, pos, "   |   Sala: "); pos = BufAppend(out, pos, rnum);
        pos = BufAppend(out, pos, "\n      Start: "); pos = BufAppend(out, pos, stime);
        pos = BufAppend(out, pos, "   |   Wynik: "); pos = BufAppend(out, pos, outcome);
        pos = BufAppend(out, pos, "   |   Przyznanie: ");
        if (StrEq(conf, "true")) pos = BufAppend(out, pos, "Tak"); else pos = BufAppend(out, pos, "Nie");
        pos = BufAppend(out, pos, "\n      Metody: "); pos = BufAppend(out, pos, methods);
        pos = BufAppend(out, pos, "\n      Transkrypt: "); pos = BufAppend(out, pos, trans);
        pos = BufAppend(out, pos, "\n  ------------------------------------------------------------------------\n");
        count++;
        p++;
    }
    if (count == 0) BufAppend(out, 0, "  Brak zaplanowanych przesluchan.\n");
}

U0 FormatRooms(U8 *json, U8 *out) {
    I32 pos = 0;
    I32 count = 0;
    U8 *p = json;
    U8 id[32], rnum[64], lvl[32], cap[32], status[64];

    while (*p != 0) {
        while (*p != 0 && *p != '{') p++;
        if (*p == 0) break;
        U8 *obj_start = p;
        while (*p != 0 && *p != '}') p++;
        if (*p == 0) break;
        U8 *obj_end = p;

        JsonGetVal(obj_start, obj_end, "\"id\"", id, 32);
        JsonGetVal(obj_start, obj_end, "\"roomNumber\"", rnum, 64);
        JsonGetVal(obj_start, obj_end, "\"dungeonLevel\"", lvl, 32);
        JsonGetVal(obj_start, obj_end, "\"capacity\"", cap, 32);
        JsonGetVal(obj_start, obj_end, "\"status\"", status, 64);

        pos = BufAppend(out, pos, "  [Sala #"); pos = BufAppend(out, pos, id);
        pos = BufAppend(out, pos, "]  "); pos = BufAppend(out, pos, rnum);
        pos = BufAppend(out, pos, "   |   Status: "); pos = BufAppend(out, pos, status);
        pos = BufAppend(out, pos, "\n      Poziom lochu: "); pos = BufAppend(out, pos, lvl);
        pos = BufAppend(out, pos, "   |   Pojemnosc: "); pos = BufAppend(out, pos, cap);
        pos = BufAppend(out, pos, "\n  ------------------------------------------------------------------------\n");
        count++;
        p++;
    }
    if (count == 0) BufAppend(out, 0, "  Brak sal w bazie.\n");
}

U0 FormatInventory(U8 *json, U8 *out) {
    I32 pos = 0;
    I32 count = 0;
    U8 *p = json;
    U8 id[32], rnum[64], iname[128], cat[64], cond[64], qtot[32], qass[32], insp[64];

    while (*p != 0) {
        while (*p != 0 && *p != '{') p++;
        if (*p == 0) break;
        U8 *obj_start = p;
        while (*p != 0 && *p != '}') p++;
        if (*p == 0) break;
        U8 *obj_end = p;

        JsonGetVal(obj_start, obj_end, "\"id\"", id, 32);
        JsonGetVal(obj_start, obj_end, "\"roomNumber\"", rnum, 64);
        JsonGetVal(obj_start, obj_end, "\"itemName\"", iname, 128);
        JsonGetVal(obj_start, obj_end, "\"category\"", cat, 64);
        JsonGetVal(obj_start, obj_end, "\"condition\"", cond, 64);
        JsonGetVal(obj_start, obj_end, "\"totalQuantity\"", qtot, 32);
        JsonGetVal(obj_start, obj_end, "\"quantityAssigned\"", qass, 32);
        JsonGetVal(obj_start, obj_end, "\"lastInspected\"", insp, 64);

        pos = BufAppend(out, pos, "  [#"); pos = BufAppend(out, pos, id);
        pos = BufAppend(out, pos, "]  "); pos = BufAppend(out, pos, iname);
        pos = BufAppend(out, pos, "  ("); pos = BufAppend(out, pos, cat);
        pos = BufAppend(out, pos, ")   |   Stan: "); pos = BufAppend(out, pos, cond);
        pos = BufAppend(out, pos, "\n      Sala: "); pos = BufAppend(out, pos, rnum);
        pos = BufAppend(out, pos, "   |   Przydzielono: "); pos = BufAppend(out, pos, qass);
        pos = BufAppend(out, pos, " / "); pos = BufAppend(out, pos, qtot);
        pos = BufAppend(out, pos, "   |   Ostatni przeglad: "); pos = BufAppend(out, pos, insp);
        pos = BufAppend(out, pos, "\n  ------------------------------------------------------------------------\n");
        count++;
        p++;
    }
    if (count == 0) BufAppend(out, 0, "  Brak narzedzi w inwentarzu.\n");
}

U0 FormatStatistics(U8 *json, U8 *out) {
    I32 pos = 0;
    U8 *end = json + StrLen(json);
    U8 total_h[32], bap[32], unbap[32], total_i[32];

    JsonGetVal(json, end, "\"totalHeretics\"", total_h, 32);
    JsonGetVal(json, end, "\"baptizedCount\"", bap, 32);
    JsonGetVal(json, end, "\"unbaptizedCount\"", unbap, 32);
    JsonGetVal(json, end, "\"totalInterrogations\"", total_i, 32);

    pos = BufAppend(out, pos, "  === PODSUMOWANIE INKWIZYCJI ===\n");
    pos = BufAppend(out, pos, "      Liczba heretykow:     "); pos = BufAppend(out, pos, total_h);
    pos = BufAppend(out, pos, "   (Ochrzczeni: "); pos = BufAppend(out, pos, bap);
    pos = BufAppend(out, pos, "  |  Nieochrzczeni: "); pos = BufAppend(out, pos, unbap);
    pos = BufAppend(out, pos, ")\n      Liczba przesluchan:   "); pos = BufAppend(out, pos, total_i);
    pos = BufAppend(out, pos, "\n\n  === WYDANE WYROKI ===\n");

    U8 *vc = StrFind(json, "\"verdictCounts\"");
    if (vc) {
        U8 *arr_start = StrFind(vc, "[");
        U8 *arr_end = 0;
        if (arr_start) arr_end = StrFind(arr_start, "]");
        if (arr_start && arr_end) {
            U8 *p = arr_start;
            U8 vname[128], vcnt[32];
            while (p < arr_end) {
                while (p < arr_end && *p != '{') p++;
                if (p >= arr_end) break;
                U8 *os = p;
                while (p < arr_end && *p != '}') p++;
                if (p >= arr_end) break;
                JsonGetVal(os, p, "\"verdict\"", vname, 128);
                JsonGetVal(os, p, "\"count\"", vcnt, 32);
                pos = BufAppend(out, pos, "      * "); pos = BufAppend(out, pos, vname);
                pos = BufAppend(out, pos, ":  "); pos = BufAppend(out, pos, vcnt);
                pos = BufAppend(out, pos, "\n");
                p++;
            }
        }
    }

    pos = BufAppend(out, pos, "\n  === RODZAJE HEREZJI ===\n");
    U8 *hc = StrFind(json, "\"heresyTypeCounts\"");
    if (hc) {
        U8 *arr_start = StrFind(hc, "[");
        U8 *arr_end = 0;
        if (arr_start) arr_end = StrFind(arr_start, "]");
        if (arr_start && arr_end) {
            U8 *p = arr_start;
            U8 hname[128], hcnt[32];
            while (p < arr_end) {
                while (p < arr_end && *p != '{') p++;
                if (p >= arr_end) break;
                U8 *os = p;
                while (p < arr_end && *p != '}') p++;
                if (p >= arr_end) break;
                JsonGetVal(os, p, "\"heresyType\"", hname, 128);
                JsonGetVal(os, p, "\"count\"", hcnt, 32);
                pos = BufAppend(out, pos, "      * "); pos = BufAppend(out, pos, hname);
                pos = BufAppend(out, pos, ":  "); pos = BufAppend(out, pos, hcnt);
                pos = BufAppend(out, pos, "\n");
                p++;
            }
        }
    }
}

U0 SetTextViewContent(U8 *text_view, U8 *text) {
    U8 *buf = gtk_text_view_get_buffer(text_view);
    gtk_text_buffer_set_text(buf, text, -1);
}

//**********************************************
// Network & Backend Communication
//**********************************************
I32 HttpRequest(U8 *method, U8 *path, U8 *json_body) {
    #ifdef _WIN32
    U8 wsa_data[512];
    if (WSAStartup(0x0202, wsa_data) != 0) return 0;
    #endif

    I64 sock = socket(2, 1, 6);
    if (sock < 0) {
        #ifdef _WIN32
        WSACleanup();
        #endif
        return 0;
    }

    U8 addr[16];
    I32 i;
    for (i = 0; i < 16; i++) addr[i] = 0;
    addr[0] = 2;    addr[1] = 0;
    addr[2] = 0x1F; addr[3] = 0x90; // Port 8080
    addr[4] = 127;  addr[5] = 0; addr[6] = 0; addr[7] = 1;

    if (connect(sock, addr, 16) < 0) {
        #ifdef _WIN32
        closesocket(sock);
        WSACleanup();
        #else
        close(sock);
        #endif
        return 0;
    }

    I32 pos = 0;
    pos = BufAppend(g_req_buffer, pos, method);
    pos = BufAppend(g_req_buffer, pos, " ");
    pos = BufAppend(g_req_buffer, pos, path);
    pos = BufAppend(g_req_buffer, pos, " HTTP/1.1\r\nHost: 127.0.0.1:8080\r\n");

    if (g_access_token[0] != 0) {
        pos = BufAppend(g_req_buffer, pos, "Authorization: Bearer ");
        pos = BufAppend(g_req_buffer, pos, g_access_token);
        pos = BufAppend(g_req_buffer, pos, "\r\n");
    }

    I32 body_len = 0;
    if (json_body != 0) body_len = StrLen(json_body);

    if (body_len > 0) {
        pos = BufAppend(g_req_buffer, pos, "Content-Type: application/json\r\nContent-Length: ");
        pos = BufAppendInt(g_req_buffer, pos, body_len);
        pos = BufAppend(g_req_buffer, pos, "\r\n");
    }

    pos = BufAppend(g_req_buffer, pos, "Connection: close\r\n\r\n");
    if (body_len > 0) {
        pos = BufAppend(g_req_buffer, pos, json_body);
    }

    send(sock, g_req_buffer, pos, 0);

    I32 total = 0;
    while (total < 32767) {
        I32 n = recv(sock, g_net_buffer + total, 32767 - total, 0);
        if (n <= 0) break;
        total += n;
    }
    g_net_buffer[total] = 0;

    #ifdef _WIN32
    closesocket(sock);
    WSACleanup();
    #else
    close(sock);
    #endif

    if (total < 12) return 0;

    I32 status = (g_net_buffer[9] - '0') * 100
               + (g_net_buffer[10] - '0') * 10
               + (g_net_buffer[11] - '0');
    "[HTTP] %s %s -> %d\n", method, path, status;
    return status;
}

//**********************************************
// JSON Payload Builders
//**********************************************
U0 BuildHereticJson(U8 *body) {
    U8 *first   = gtk_entry_get_text(g_reg_first);
    U8 *last    = gtk_entry_get_text(g_reg_last);
    U8 *age     = gtk_entry_get_text(g_reg_age);
    U8 *heresy  = gtk_entry_get_text(g_reg_heresy);
    U8 *verdict = gtk_entry_get_text(g_reg_verdict);
    I32 baptized = gtk_toggle_button_get_active(g_reg_baptized);

    I32 p = 0;
    p = BufAppend(body, p, "{\"firstName\":\"");
    p = BufAppend(body, p, first);
    p = BufAppend(body, p, "\",\"lastName\":\"");
    p = BufAppend(body, p, last);
    p = BufAppend(body, p, "\",\"age\":");
    if (StrLen(age) > 0) p = BufAppend(body, p, age); else p = BufAppend(body, p, "0");
    p = BufAppend(body, p, ",\"baptized\":");
    if (baptized) p = BufAppend(body, p, "true"); else p = BufAppend(body, p, "false");
    p = BufAppend(body, p, ",\"heresyType\":\"");
    p = BufAppend(body, p, heresy);
    p = BufAppend(body, p, "\",\"verdict\":\"");
    p = BufAppend(body, p, verdict);
    p = BufAppend(body, p, "\"}");
}

U0 BuildInterrogationJson(U8 *body) {
    U8 *h_id    = gtk_entry_get_text(g_int_heretic_id);
    U8 *i_id    = gtk_entry_get_text(g_int_inquisitor_id);
    U8 *r_id    = gtk_entry_get_text(g_int_room_id);
    U8 *start   = gtk_entry_get_text(g_int_start);
    U8 *methods = gtk_entry_get_text(g_int_methods);
    U8 *outcome = gtk_entry_get_text(g_int_outcome);
    U8 *trans   = gtk_entry_get_text(g_int_transcript);

    I32 p = 0;
    p = BufAppend(body, p, "{\"hereticId\":");
    if (StrLen(h_id) > 0) p = BufAppend(body, p, h_id); else p = BufAppend(body, p, "1");
    p = BufAppend(body, p, ",\"inquisitorId\":");
    if (StrLen(i_id) > 0) p = BufAppend(body, p, i_id); else p = BufAppend(body, p, "1");
    p = BufAppend(body, p, ",\"roomId\":");
    if (StrLen(r_id) > 0) p = BufAppend(body, p, r_id); else p = BufAppend(body, p, "1");
    p = BufAppend(body, p, ",\"startTime\":\"");
    if (StrLen(start) > 0) p = BufAppend(body, p, start); else p = BufAppend(body, p, "2026-12-20T12:00:00Z");
    p = BufAppend(body, p, "\",\"methods\":\"");
    p = BufAppend(body, p, methods);
    p = BufAppend(body, p, "\",\"confessionObtained\":false,\"outcome\":\"");
    p = BufAppend(body, p, outcome);
    p = BufAppend(body, p, "\",\"transcript\":\"");
    p = BufAppend(body, p, trans);
    p = BufAppend(body, p, "\"}");
}

U0 BuildRoomJson(U8 *body) {
    U8 *rnum  = gtk_entry_get_text(g_inv_room_num);
    U8 *level = gtk_entry_get_text(g_inv_level);
    U8 *cap   = gtk_entry_get_text(g_inv_cap);
    U8 *stat  = gtk_entry_get_text(g_inv_status_in);

    I32 p = 0;
    p = BufAppend(body, p, "{\"roomNumber\":\"");
    p = BufAppend(body, p, rnum);
    p = BufAppend(body, p, "\",\"dungeonLevel\":");
    if (StrLen(level) > 0) p = BufAppend(body, p, level); else p = BufAppend(body, p, "1");
    p = BufAppend(body, p, ",\"capacity\":");
    if (StrLen(cap) > 0) p = BufAppend(body, p, cap); else p = BufAppend(body, p, "2");
    if (StrLen(stat) > 0) {
        p = BufAppend(body, p, ",\"status\":\"");
        p = BufAppend(body, p, stat);
        p = BufAppend(body, p, "\"");
    }
    p = BufAppend(body, p, "}");
}

//**********************************************
// Button Handlers
//**********************************************
U0 OnTestPingClicked(U8 *widget, U8 *data) {
    I32 status = HttpRequest("GET", "/ping", 0);
    if (status == 200) {
        gtk_label_set_text(g_net_status_label, "Status: Polaczono z serwerem Java (HTTP 200 OK)");
    } else {
        gtk_label_set_text(g_net_status_label, "Status: Blad polaczenia z 127.0.0.1:8080");
    }
}

U0 OnLoginClicked(U8 *widget, U8 *data) {
    U8 *user = gtk_entry_get_text(g_login_user);
    U8 *pass = gtk_entry_get_text(g_login_pass);

    U8 body[512];
    I32 p = 0;
    p = BufAppend(body, p, "{\"username\":\"");
    p = BufAppend(body, p, user);
    p = BufAppend(body, p, "\",\"password\":\"");
    p = BufAppend(body, p, pass);
    p = BufAppend(body, p, "\"}");

    I32 status = HttpRequest("POST", "/api/v1/auth/login", body);
    if (status == 200 && JsonGetString(g_net_buffer, "\"accessToken\"", g_access_token, 1024)) {
        gtk_label_set_text(g_net_status_label, "Status: Zalogowano! Token JWT zapisany.");
    } else if (status == 0) {
        gtk_label_set_text(g_net_status_label, "Status: Serwer offline.");
    } else {
        gtk_label_set_text(g_net_status_label, "Status: Blad logowania (sprawdz login/haslo).");
    }
}

// --- Heretics CRUD ---
U0 OnLoadHereticsClicked(U8 *widget, U8 *data) {
    U8 *filter = gtk_entry_get_text(g_reg_filter);
    U8 path[512];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/heretics");
    if (StrLen(filter) > 0) {
        p = BufAppend(path, p, "?heresyType=");
        p = BufAppend(path, p, filter);
    }

    I32 status = HttpRequest("GET", path, 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        FormatHeretics(g_body_buffer, g_fmt_buffer);
        SetTextViewContent(g_reg_list_view, g_fmt_buffer);
        gtk_label_set_text(g_reg_status, "Pobrano rejestr grzechow (HTTP 200).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_reg_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_reg_status, "Blad pobierania listy heretykow.");
    }
}

U0 OnLoadHereticByIdClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_reg_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_reg_status, "Podaj ID heretyka do wczytania.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/heretics/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("GET", path, 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        U8 *end = g_body_buffer + StrLen(g_body_buffer);
        SetEntryFromJson(g_reg_first,   g_body_buffer, end, "\"firstName\"");
        SetEntryFromJson(g_reg_last,    g_body_buffer, end, "\"lastName\"");
        SetEntryFromJson(g_reg_age,     g_body_buffer, end, "\"age\"");
        SetEntryFromJson(g_reg_heresy,  g_body_buffer, end, "\"heresyType\"");
        SetEntryFromJson(g_reg_verdict, g_body_buffer, end, "\"verdict\"");

        U8 bap[16];
        JsonGetVal(g_body_buffer, end, "\"baptized\"", bap, 16);
        if (StrEq(bap, "true")) gtk_toggle_button_set_active(g_reg_baptized, 1);
        else gtk_toggle_button_set_active(g_reg_baptized, 0);

        gtk_label_set_text(g_reg_status, "Wczytano dane heretyka do formularza.");
    } else if (status == 404) {
        gtk_label_set_text(g_reg_status, "Nie znaleziono heretyka o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_reg_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_reg_status, "Blad wczytywania heretyka.");
    }
}

U0 OnRegisterHereticClicked(U8 *widget, U8 *data) {
    U8 body[1024];
    BuildHereticJson(body);

    I32 status = HttpRequest("POST", "/api/v1/heretics", body);
    if (status == 201) {
        gtk_label_set_text(g_reg_status, "Heretyk zgloszony do bazy (HTTP 201)!");
        OnLoadHereticsClicked(0, 0);
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_reg_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_reg_status, "Blad zapisu (sprawdz pola lub terminal).");
    }
}

U0 OnUpdateHereticClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_reg_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_reg_status, "Podaj ID heretyka do edycji.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/heretics/");
    p = BufAppend(path, p, id);

    U8 body[1024];
    BuildHereticJson(body);

    I32 status = HttpRequest("PUT", path, body);
    if (status == 200) {
        gtk_label_set_text(g_reg_status, "Zaktualizowano akta heretyka (HTTP 200)!");
        OnLoadHereticsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_reg_status, "Nie znaleziono heretyka o podanym ID (HTTP 404).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_reg_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_reg_status, "Blad edycji heretyka (sprawdz pola/terminal).");
    }
}

U0 OnDeleteHereticClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_reg_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_reg_status, "Podaj ID heretyka do usuniecia.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/heretics/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("DELETE", path, 0);
    if (status == 204 || status == 200) {
        gtk_label_set_text(g_reg_status, "Usunieto heretyka z rejestru (HTTP 204)!");
        OnLoadHereticsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_reg_status, "Nie znaleziono heretyka o podanym ID (HTTP 404).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_reg_status, "Brak uprawnien (wymagana rola ADMIN).");
    } else {
        gtk_label_set_text(g_reg_status, "Blad usuwania heretyka (sprawdz terminal).");
    }
}

// --- Interrogations CRUD ---
U0 OnLoadInterrogationsClicked(U8 *widget, U8 *data) {
    I32 status = HttpRequest("GET", "/api/v1/interrogations", 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        FormatInterrogations(g_body_buffer, g_fmt_buffer);
        SetTextViewContent(g_int_list_view, g_fmt_buffer);
        gtk_label_set_text(g_int_status, "Pobrano liste przesluchan (HTTP 200).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_int_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_int_status, "Blad pobierania przesluchan.");
    }
}

U0 OnLoadInterrogationByIdClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_int_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_int_status, "Podaj ID przesluchania do wczytania.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/interrogations/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("GET", path, 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        U8 *end = g_body_buffer + StrLen(g_body_buffer);
        SetEntryFromJson(g_int_heretic_id,    g_body_buffer, end, "\"hereticId\"");
        SetEntryFromJson(g_int_inquisitor_id, g_body_buffer, end, "\"inquisitorId\"");
        SetEntryFromJson(g_int_room_id,       g_body_buffer, end, "\"roomId\"");
        SetEntryFromJson(g_int_start,         g_body_buffer, end, "\"startTime\"");
        SetEntryFromJson(g_int_methods,       g_body_buffer, end, "\"methods\"");
        SetEntryFromJson(g_int_outcome,       g_body_buffer, end, "\"outcome\"");
        SetEntryFromJson(g_int_transcript,    g_body_buffer, end, "\"latestTranscript\"");
        gtk_label_set_text(g_int_status, "Wczytano dane przesluchania do formularza.");
    } else if (status == 404) {
        gtk_label_set_text(g_int_status, "Nie znaleziono przesluchania o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_int_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_int_status, "Blad wczytywania przesluchania.");
    }
}

U0 OnScheduleInterrogationClicked(U8 *widget, U8 *data) {
    U8 body[2048];
    BuildInterrogationJson(body);

    I32 status = HttpRequest("POST", "/api/v1/interrogations", body);
    if (status == 201) {
        gtk_label_set_text(g_int_status, "Przesluchanie zaplanowane (HTTP 201)!");
        OnLoadInterrogationsClicked(0, 0);
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_int_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_int_status, "Blad zapisu przesluchania (sprawdz terminal).");
    }
}

U0 OnUpdateInterrogationClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_int_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_int_status, "Podaj ID przesluchania do edycji.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/interrogations/");
    p = BufAppend(path, p, id);

    U8 body[2048];
    BuildInterrogationJson(body);

    I32 status = HttpRequest("PUT", path, body);
    if (status == 200) {
        gtk_label_set_text(g_int_status, "Zaktualizowano przesluchanie (HTTP 200)!");
        OnLoadInterrogationsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_int_status, "Nie znaleziono przesluchania o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_int_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_int_status, "Blad edycji przesluchania (sprawdz terminal).");
    }
}

U0 OnDeleteInterrogationClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_int_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_int_status, "Podaj ID przesluchania do usuniecia.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/interrogations/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("DELETE", path, 0);
    if (status == 204 || status == 200) {
        gtk_label_set_text(g_int_status, "Usunieto przesluchanie (HTTP 204)!");
        OnLoadInterrogationsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_int_status, "Nie znaleziono przesluchania o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_int_status, "Brak uprawnien (wymagana rola ADMIN).");
    } else {
        gtk_label_set_text(g_int_status, "Blad usuwania przesluchania (sprawdz terminal).");
    }
}

// --- Rooms & Inventory CRUD ---
U0 OnLoadRoomsClicked(U8 *widget, U8 *data) {
    I32 status = HttpRequest("GET", "/api/v1/rooms", 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        FormatRooms(g_body_buffer, g_fmt_buffer);
        SetTextViewContent(g_inv_list_view, g_fmt_buffer);
        gtk_label_set_text(g_inv_status, "Pobrano liste sal (HTTP 200).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_inv_status, "Blad pobierania sal.");
    }
}

U0 OnLoadRoomByIdClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_inv_room_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_inv_status, "Podaj ID sali do wczytania.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/rooms/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("GET", path, 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        U8 *end = g_body_buffer + StrLen(g_body_buffer);
        SetEntryFromJson(g_inv_room_num,  g_body_buffer, end, "\"roomNumber\"");
        SetEntryFromJson(g_inv_level,     g_body_buffer, end, "\"dungeonLevel\"");
        SetEntryFromJson(g_inv_cap,       g_body_buffer, end, "\"capacity\"");
        SetEntryFromJson(g_inv_status_in, g_body_buffer, end, "\"status\"");
        gtk_label_set_text(g_inv_status, "Wczytano dane sali do formularza.");
    } else if (status == 404) {
        gtk_label_set_text(g_inv_status, "Nie znaleziono sali o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_inv_status, "Blad wczytywania sali.");
    }
}

U0 OnLoadInventoryClicked(U8 *widget, U8 *data) {
    I32 status = HttpRequest("GET", "/api/v1/inventory", 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        FormatInventory(g_body_buffer, g_fmt_buffer);
        SetTextViewContent(g_inv_list_view, g_fmt_buffer);
        gtk_label_set_text(g_inv_status, "Pobrano inwentarz narzedzi (HTTP 200).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_inv_status, "Blad pobierania inwentarza.");
    }
}

U0 OnCreateRoomClicked(U8 *widget, U8 *data) {
    U8 body[1024];
    BuildRoomJson(body);

    I32 status = HttpRequest("POST", "/api/v1/rooms", body);
    if (status == 201) {
        gtk_label_set_text(g_inv_status, "Sala dodana do bazy (HTTP 201)!");
        OnLoadRoomsClicked(0, 0);
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_inv_status, "Blad dodawania sali (sprawdz terminal).");
    }
}

U0 OnUpdateRoomClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_inv_room_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_inv_status, "Podaj ID sali do edycji.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/rooms/");
    p = BufAppend(path, p, id);

    U8 body[1024];
    BuildRoomJson(body);

    I32 status = HttpRequest("PUT", path, body);
    if (status == 200) {
        gtk_label_set_text(g_inv_status, "Zaktualizowano sale (HTTP 200)!");
        OnLoadRoomsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_inv_status, "Nie znaleziono sali o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_inv_status, "Blad edycji sali (sprawdz terminal).");
    }
}

U0 OnDeleteRoomClicked(U8 *widget, U8 *data) {
    U8 *id = gtk_entry_get_text(g_inv_room_id);
    if (StrLen(id) == 0) {
        gtk_label_set_text(g_inv_status, "Podaj ID sali do usuniecia.");
        return;
    }

    U8 path[128];
    I32 p = 0;
    p = BufAppend(path, p, "/api/v1/rooms/");
    p = BufAppend(path, p, id);

    I32 status = HttpRequest("DELETE", path, 0);
    if (status == 204 || status == 200) {
        gtk_label_set_text(g_inv_status, "Usunieto sale (HTTP 204)!");
        OnLoadRoomsClicked(0, 0);
    } else if (status == 404) {
        gtk_label_set_text(g_inv_status, "Nie znaleziono sali o podanym ID.");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_inv_status, "Brak uprawnien (wymagana rola ADMIN).");
    } else {
        gtk_label_set_text(g_inv_status, "Blad usuwania sali (sprawdz terminal).");
    }
}

// --- Statistics ---
U0 OnLoadStatsClicked(U8 *widget, U8 *data) {
    I32 status = HttpRequest("GET", "/api/v1/statistics/verdicts", 0);
    if (status == 200) {
        ExtractJsonBody(g_net_buffer, g_body_buffer);
        FormatStatistics(g_body_buffer, g_fmt_buffer);
        SetTextViewContent(g_stat_view, g_fmt_buffer);
        gtk_label_set_text(g_stat_status, "Pobrano statystyki stosow (HTTP 200).");
    } else if (status == 401 || status == 403) {
        gtk_label_set_text(g_stat_status, "Brak autoryzacji - zaloguj sie w Glownej Sali.");
    } else {
        gtk_label_set_text(g_stat_status, "Blad pobierania statystyk.");
    }
}

//**********************************************
// UI Component Functions
//**********************************************
U8* CreateScrollableTextView(U8 **out_text_view, I32 height) {
    U8 *scroll = gtk_scrolled_window_new(0, 0);
    gtk_scrolled_window_set_policy(scroll, 2, 1); // NEVER horizontal, AUTOMATIC vertical
    gtk_widget_set_size_request(scroll, -1, height);

    U8 *tv = gtk_text_view_new();
    gtk_text_view_set_editable(tv, 0);
    gtk_text_view_set_cursor_visible(tv, 0);
    gtk_text_view_set_wrap_mode(tv, 3); // GTK_WRAP_WORD_CHAR
    gtk_text_view_set_left_margin(tv, 12);
    gtk_text_view_set_right_margin(tv, 12);
    gtk_text_view_set_top_margin(tv, 10);
    gtk_text_view_set_bottom_margin(tv, 10);

    gtk_container_add(scroll, tv);
    *out_text_view = tv;
    return scroll;
}

U8* CreateSplashTab() {
    U8 *box = gtk_box_new(1, 0);
    U8 *cross_label = gtk_label_new("✝");
    gtk_widget_set_name(cross_label, "cross_label");
    gtk_box_pack_start(box, cross_label, 1, 1, 0);
    return box;
}

U8* CreateMenuTab() {
    U8 *box = gtk_box_new(1, 15);
    U8 *title = gtk_label_new("Nikt nie spodziewa sie\nHiszpanskiej Inkwizycji!");
    gtk_widget_set_name(title, "title_label");
    gtk_box_pack_start(box, title, 1, 1, 0);

    g_login_user = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_login_user, "Login (np. admin)");
    gtk_box_pack_start(box, g_login_user, 0, 0, 5);

    g_login_pass = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_login_pass, "Haslo");
    gtk_entry_set_visibility(g_login_pass, 0);
    gtk_box_pack_start(box, g_login_pass, 0, 0, 5);

    U8 *btn_login = gtk_button_new_with_label("Zaloguj sie");
    g_signal_connect_data(btn_login, "clicked", &OnLoginClicked, 0, 0, 0);
    gtk_box_pack_start(box, btn_login, 0, 0, 5);

    U8 *btn_ping = gtk_button_new_with_label("Sprawdz polaczenie z serwerem");
    g_signal_connect_data(btn_ping, "clicked", &OnTestPingClicked, 0, 0, 0);
    gtk_box_pack_start(box, btn_ping, 0, 0, 5);

    g_net_status_label = gtk_label_new("Status polaczenia: Nieznany");
    gtk_widget_set_name(g_net_status_label, "status_label");
    gtk_box_pack_start(box, g_net_status_label, 0, 0, 10);

    return box;
}

U8* CreateRegisterTab() {
    U8 *box = gtk_box_new(1, 6);

    U8 *row1 = gtk_box_new(0, 8);
    g_reg_first = gtk_entry_new(); gtk_entry_set_placeholder_text(g_reg_first, "Imie heretyka");
    g_reg_last  = gtk_entry_new(); gtk_entry_set_placeholder_text(g_reg_last, "Nazwisko heretyka");
    g_reg_age   = gtk_entry_new(); gtk_entry_set_placeholder_text(g_reg_age, "Wiek");
    gtk_box_pack_start(row1, g_reg_first, 1, 1, 0);
    gtk_box_pack_start(row1, g_reg_last, 1, 1, 0);
    gtk_box_pack_start(row1, g_reg_age, 0, 0, 0);

    U8 *row2 = gtk_box_new(0, 8);
    g_reg_heresy   = gtk_entry_new(); gtk_entry_set_placeholder_text(g_reg_heresy, "Rodzaj herezji");
    g_reg_verdict  = gtk_entry_new(); gtk_entry_set_placeholder_text(g_reg_verdict, "Wyrok");
    g_reg_baptized = gtk_check_button_new_with_label("Ochrzczony");
    gtk_box_pack_start(row2, g_reg_heresy, 1, 1, 0);
    gtk_box_pack_start(row2, g_reg_verdict, 1, 1, 0);
    gtk_box_pack_start(row2, g_reg_baptized, 0, 0, 0);

    U8 *row_actions = gtk_box_new(0, 8);
    U8 *btn_add = gtk_button_new_with_label("Zglos na stos");
    g_signal_connect_data(btn_add, "clicked", &OnRegisterHereticClicked, 0, 0, 0);
    g_reg_id = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_reg_id, "ID");
    U8 *btn_fetch = gtk_button_new_with_label("Wczytaj");
    g_signal_connect_data(btn_fetch, "clicked", &OnLoadHereticByIdClicked, 0, 0, 0);
    U8 *btn_edit = gtk_button_new_with_label("Edytuj");
    g_signal_connect_data(btn_edit, "clicked", &OnUpdateHereticClicked, 0, 0, 0);
    U8 *btn_del = gtk_button_new_with_label("Usun");
    g_signal_connect_data(btn_del, "clicked", &OnDeleteHereticClicked, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_add, 1, 1, 0);
    gtk_box_pack_start(row_actions, g_reg_id, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_fetch, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_edit, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_del, 0, 0, 0);

    U8 *row_filter = gtk_box_new(0, 8);
    g_reg_filter = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_reg_filter, "Filtruj po rodzaju herezji (opcjonalnie)");
    U8 *btn_load = gtk_button_new_with_label("Pobierz / Filtruj liste");
    g_signal_connect_data(btn_load, "clicked", &OnLoadHereticsClicked, 0, 0, 0);
    gtk_box_pack_start(row_filter, g_reg_filter, 1, 1, 0);
    gtk_box_pack_start(row_filter, btn_load, 0, 0, 0);

    g_reg_status = gtk_label_new("");
    gtk_widget_set_name(g_reg_status, "status_label");

    U8 *scroll = CreateScrollableTextView(&g_reg_list_view, 230);

    gtk_box_pack_start(box, row1, 0, 0, 2);
    gtk_box_pack_start(box, row2, 0, 0, 2);
    gtk_box_pack_start(box, row_actions, 0, 0, 2);
    gtk_box_pack_start(box, row_filter, 0, 0, 2);
    gtk_box_pack_start(box, g_reg_status, 0, 0, 2);
    gtk_box_pack_start(box, scroll, 1, 1, 4);

    return box;
}

U8* CreateInterrogationTab() {
    U8 *box = gtk_box_new(1, 6);

    U8 *row1 = gtk_box_new(0, 8);
    g_int_heretic_id    = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_heretic_id, "ID Heretyka (np. 1)");
    g_int_inquisitor_id = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_inquisitor_id, "ID Inkwizytora (np. 1)");
    g_int_room_id       = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_room_id, "ID Sali (np. 1)");
    gtk_box_pack_start(row1, g_int_heretic_id, 1, 1, 0);
    gtk_box_pack_start(row1, g_int_inquisitor_id, 1, 1, 0);
    gtk_box_pack_start(row1, g_int_room_id, 1, 1, 0);

    U8 *row2 = gtk_box_new(0, 8);
    g_int_start   = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_start, "Start UTC (2026-12-20T12:00:00Z)");
    g_int_methods = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_methods, "Metody przesluchania");
    gtk_box_pack_start(row2, g_int_start, 1, 1, 0);
    gtk_box_pack_start(row2, g_int_methods, 1, 1, 0);

    U8 *row3 = gtk_box_new(0, 8);
    g_int_outcome    = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_outcome, "Wynik (outcome)");
    g_int_transcript = gtk_entry_new(); gtk_entry_set_placeholder_text(g_int_transcript, "Transkrypt");
    gtk_box_pack_start(row3, g_int_outcome, 1, 1, 0);
    gtk_box_pack_start(row3, g_int_transcript, 1, 1, 0);

    U8 *row_btns = gtk_box_new(0, 8);
    U8 *btn_sched = gtk_button_new_with_label("Zaplanuj");
    g_signal_connect_data(btn_sched, "clicked", &OnScheduleInterrogationClicked, 0, 0, 0);
    g_int_id = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_int_id, "ID");
    U8 *btn_fetch = gtk_button_new_with_label("Wczytaj");
    g_signal_connect_data(btn_fetch, "clicked", &OnLoadInterrogationByIdClicked, 0, 0, 0);
    U8 *btn_edit = gtk_button_new_with_label("Edytuj");
    g_signal_connect_data(btn_edit, "clicked", &OnUpdateInterrogationClicked, 0, 0, 0);
    U8 *btn_del = gtk_button_new_with_label("Usun");
    g_signal_connect_data(btn_del, "clicked", &OnDeleteInterrogationClicked, 0, 0, 0);
    U8 *btn_load = gtk_button_new_with_label("Odswiez");
    g_signal_connect_data(btn_load, "clicked", &OnLoadInterrogationsClicked, 0, 0, 0);
    gtk_box_pack_start(row_btns, btn_sched, 1, 1, 0);
    gtk_box_pack_start(row_btns, g_int_id, 0, 0, 0);
    gtk_box_pack_start(row_btns, btn_fetch, 0, 0, 0);
    gtk_box_pack_start(row_btns, btn_edit, 0, 0, 0);
    gtk_box_pack_start(row_btns, btn_del, 0, 0, 0);
    gtk_box_pack_start(row_btns, btn_load, 0, 0, 0);

    g_int_status = gtk_label_new("");
    gtk_widget_set_name(g_int_status, "status_label");

    U8 *scroll = CreateScrollableTextView(&g_int_list_view, 220);

    gtk_box_pack_start(box, row1, 0, 0, 2);
    gtk_box_pack_start(box, row2, 0, 0, 2);
    gtk_box_pack_start(box, row3, 0, 0, 2);
    gtk_box_pack_start(box, row_btns, 0, 0, 2);
    gtk_box_pack_start(box, g_int_status, 0, 0, 2);
    gtk_box_pack_start(box, scroll, 1, 1, 4);

    return box;
}

U8* CreateInventoryTab() {
    U8 *box = gtk_box_new(1, 6);

    U8 *row1 = gtk_box_new(0, 8);
    g_inv_room_num  = gtk_entry_new(); gtk_entry_set_placeholder_text(g_inv_room_num, "Numer Sali (np. B-101)");
    g_inv_level     = gtk_entry_new(); gtk_entry_set_placeholder_text(g_inv_level, "Poziom lochu (np. -2)");
    gtk_box_pack_start(row1, g_inv_room_num, 1, 1, 0);
    gtk_box_pack_start(row1, g_inv_level, 1, 1, 0);

    U8 *row2 = gtk_box_new(0, 8);
    g_inv_cap       = gtk_entry_new(); gtk_entry_set_placeholder_text(g_inv_cap, "Pojemnosc (np. 4)");
    g_inv_status_in = gtk_entry_new(); gtk_entry_set_placeholder_text(g_inv_status_in, "Status (AVAILABLE / OCCUPIED / MAINTENANCE)");
    gtk_box_pack_start(row2, g_inv_cap, 1, 1, 0);
    gtk_box_pack_start(row2, g_inv_status_in, 1, 1, 0);

    U8 *row_actions = gtk_box_new(0, 8);
    U8 *btn_add = gtk_button_new_with_label("Dodaj Sale");
    g_signal_connect_data(btn_add, "clicked", &OnCreateRoomClicked, 0, 0, 0);
    g_inv_room_id = gtk_entry_new();
    gtk_entry_set_placeholder_text(g_inv_room_id, "ID Sali");
    U8 *btn_fetch = gtk_button_new_with_label("Wczytaj");
    g_signal_connect_data(btn_fetch, "clicked", &OnLoadRoomByIdClicked, 0, 0, 0);
    U8 *btn_edit = gtk_button_new_with_label("Edytuj");
    g_signal_connect_data(btn_edit, "clicked", &OnUpdateRoomClicked, 0, 0, 0);
    U8 *btn_del = gtk_button_new_with_label("Usun");
    g_signal_connect_data(btn_del, "clicked", &OnDeleteRoomClicked, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_add, 1, 1, 0);
    gtk_box_pack_start(row_actions, g_inv_room_id, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_fetch, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_edit, 0, 0, 0);
    gtk_box_pack_start(row_actions, btn_del, 0, 0, 0);

    U8 *row_views = gtk_box_new(0, 8);
    U8 *btn_rooms = gtk_button_new_with_label("Pokaz Sale");
    g_signal_connect_data(btn_rooms, "clicked", &OnLoadRoomsClicked, 0, 0, 0);
    U8 *btn_items = gtk_button_new_with_label("Pokaz Narzedzia");
    g_signal_connect_data(btn_items, "clicked", &OnLoadInventoryClicked, 0, 0, 0);
    gtk_box_pack_start(row_views, btn_rooms, 1, 1, 0);
    gtk_box_pack_start(row_views, btn_items, 1, 1, 0);

    g_inv_status = gtk_label_new("");
    gtk_widget_set_name(g_inv_status, "status_label");

    U8 *scroll = CreateScrollableTextView(&g_inv_list_view, 230);

    gtk_box_pack_start(box, row1, 0, 0, 2);
    gtk_box_pack_start(box, row2, 0, 0, 2);
    gtk_box_pack_start(box, row_actions, 0, 0, 2);
    gtk_box_pack_start(box, row_views, 0, 0, 2);
    gtk_box_pack_start(box, g_inv_status, 0, 0, 2);
    gtk_box_pack_start(box, scroll, 1, 1, 4);

    return box;
}

U8* CreateStatsTab() {
    U8 *box = gtk_box_new(1, 10);

    U8 *btn_load = gtk_button_new_with_label("Odswiez Statystyki Stosow");
    g_signal_connect_data(btn_load, "clicked", &OnLoadStatsClicked, 0, 0, 0);

    g_stat_status = gtk_label_new("");
    gtk_widget_set_name(g_stat_status, "status_label");

    U8 *scroll = CreateScrollableTextView(&g_stat_view, 420);

    gtk_box_pack_start(box, btn_load, 0, 0, 5);
    gtk_box_pack_start(box, g_stat_status, 0, 0, 5);
    gtk_box_pack_start(box, scroll, 1, 1, 5);

    return box;
}

//**********************************************
// Application Entry Point
//**********************************************
U0 Main() {
    I32 argc = 0;
    U8 **argv = 0;

    gtk_init(&argc, &argv);
    FcConfigAppFontAddFile(0, "font.ttf");

    U8 *provider = gtk_css_provider_new();
    U8 *css =
    "window { background-image: radial-gradient(circle at center, #4a1010 0%, #1c0404 55%, #050101 100%); }\n"
    "#main_box { border: 6px double #d4af37; padding: 20px; background-color: rgba(0, 0, 0, 0.25); }\n"
    "#cross_label { font-size: 200px; color: #d4af37; text-shadow: 0 0 40px #ff0000, 0 0 15px #ff0000; margin-top: 80px; }\n"
    "label { color: #d4af37; font-family: \"SanMarco\", serif; text-shadow: 2px 2px 4px #000000; font-size: 20px; }\n"
    "button { background-image: linear-gradient(to bottom, #5c0000, #2b0000); color: #d4af37; font-family: \"SanMarco\", serif; font-size: 18px; border: 2px solid #1a0000; border-radius: 4px; box-shadow: inset 0 0 4px #ff4d4d, 0 4px 8px rgba(0,0,0,0.9); padding: 10px; transition: all 150ms ease-in-out; }\n"
    "button:hover { background-image: linear-gradient(to bottom, #8a0000, #4d0000); border-color: #d4af37; box-shadow: inset 0 0 8px #ff4d4d, 0 4px 12px rgba(0,0,0,1); }\n"
    "button:active { background-image: linear-gradient(to bottom, #3a0000, #1a0000); box-shadow: inset 0 4px 10px rgba(0,0,0,0.9); color: #a88a2d; }\n"
    "button:checked { background-image: linear-gradient(to bottom, #1a0000, #050000); border-color: #d4af37; box-shadow: inset 0 4px 12px rgba(0,0,0,1); color: #886a1d; }\n"
    "button:checked:hover { background-image: linear-gradient(to bottom, #1a0000, #050000); box-shadow: inset 0 4px 12px rgba(0,0,0,1); }\n"
    "entry { background-color: rgba(15, 3, 3, 0.72); color: #e8d08b; border: 2px solid #5c0000; border-radius: 2px; box-shadow: inset 3px 3px 6px rgba(0,0,0,0.85); font-family: \"SanMarco\", serif; font-size: 18px; padding: 8px; }\n"
    "entry:focus { border-color: #d4af37; }\n"
    "checkbutton { color: #d4af37; font-family: \"SanMarco\", serif; font-size: 18px; }\n"
    "scrolledwindow { background-color: rgba(12, 2, 2, 0.50); border: 2px solid #5c0000; border-radius: 4px; box-shadow: inset 0 0 12px rgba(0,0,0,0.85); }\n"
    "textview, textview text { background-color: transparent; color: #f0d999; font-family: serif; font-size: 15px; }\n"
    "scrollbar trough { background-color: rgba(10, 2, 2, 0.6); }\n"
    "scrollbar slider { background-color: #5c0000; border: 1px solid #d4af37; border-radius: 3px; min-width: 8px; }\n"
    "scrollbar slider:hover { background-color: #8a0000; }\n"
    "#title_label { font-size: 48px; color: #ff2a2a; text-shadow: 0 0 15px #ff0000, 4px 4px 6px #000000; }\n"
    "#status_label { font-size: 18px; color: #d4af37; text-shadow: 1px 1px 3px #000000; margin-top: 4px; }";

    gtk_css_provider_load_from_data(provider, css, -1, 0);
    U8 *display = gdk_display_get_default();
    U8 *screen = gdk_display_get_default_screen(display);
    gtk_style_context_add_provider_for_screen(screen, provider, 800);

    g_win = gtk_window_new(0);
    gtk_window_set_title(g_win, "Spanish Inquisition CMS");
    gtk_window_set_default_size(g_win, 1000, 750);
    gtk_widget_set_opacity(g_win, 0.0);

    g_signal_connect_data(g_win, "destroy", &QuitHandler, 0, 0, 0);

    U8 *vbox = gtk_box_new(1, 0);
    gtk_widget_set_name(vbox, "main_box");
    gtk_container_set_border_width(vbox, 15);
    gtk_container_add(g_win, vbox);

    g_stack = gtk_stack_new();
    gtk_stack_set_transition_type(g_stack, 1);
    gtk_stack_set_transition_duration(g_stack, 2500);

    g_switcher = gtk_stack_switcher_new();
    gtk_stack_switcher_set_stack(g_switcher, g_stack);

    gtk_box_pack_start(vbox, g_switcher, 0, 0, 15);
    gtk_box_pack_start(vbox, g_stack, 1, 1, 0);

    U8 *splash_box = CreateSplashTab();
    gtk_stack_add_named(g_stack, splash_box, "splash");

    U8 *menu_box = CreateMenuTab();
    U8 *reg_box  = CreateRegisterTab();
    U8 *int_box  = CreateInterrogationTab();
    U8 *inv_box  = CreateInventoryTab();
    U8 *stat_box = CreateStatsTab();

    gtk_stack_add_titled(g_stack, menu_box, "menu", "Glowna Sala");
    gtk_stack_add_titled(g_stack, reg_box, "register", "Rejestr Grzechow");
    gtk_stack_add_titled(g_stack, int_box, "interrogation", "Zarzadzanie Przesluchaniami");
    gtk_stack_add_titled(g_stack, inv_box, "inventory", "Inwentarz Sali");
    gtk_stack_add_titled(g_stack, stat_box, "stats", "Statystyki Stosow");

    gtk_widget_show_all(g_win);
    gtk_widget_set_opacity(g_switcher, 0.0);

    g_timeout_add(50, &FadeInTick, 0);
    g_timeout_add(2500, &SplashToMenu, 0);

    gtk_main();
}
Main;
